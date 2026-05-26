package ma.dinoinsure.gateway.controller;

import io.grpc.stub.StreamObserver;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.chat.v1.ChatChunkGrpc;
import ma.dinoinsure.chat.v1.ChatRequestGrpc;
import ma.dinoinsure.chat.v1.ChatServiceGrpcGrpc;
import ma.dinoinsure.common.v1.Language;
import ma.dinoinsure.gateway.dto.rest.ChatRestRequest;
import ma.dinoinsure.policy.v1.GetUserPoliciesRequestGrpc;
import ma.dinoinsure.policy.v1.PolicyServiceGrpcGrpc;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final PolicyServiceGrpcGrpc.PolicyServiceGrpcBlockingStub policyStub;
    private final ChatServiceGrpcGrpc.ChatServiceGrpcStub chatStub;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    @PostMapping(value = "/message", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestBody ChatRestRequest chatRequest, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        SseEmitter emitter = new SseEmitter(120_000L);

        executor.execute(() -> {
            try {
                var policiesResponse = policyStub.getUserPolicies(
                        GetUserPoliciesRequestGrpc.newBuilder().setUserId(userId).build()
                );

                Language language = switch (chatRequest.language()) {
                    case "AR" -> Language.LANGUAGE_AR;
                    case "DARIJA" -> Language.LANGUAGE_DARIJA;
                    default -> Language.LANGUAGE_FR;
                };

                var grpcRequest = ChatRequestGrpc.newBuilder()
                        .setConversationId(chatRequest.conversationId())
                        .setUserId(userId)
                        .setMessage(chatRequest.message())
                        .setLanguage(language)
                        .addAllPolicies(policiesResponse.getPoliciesList())
                        .build();

                chatStub.chat(grpcRequest, new StreamObserver<>() {
                    @Override
                    public void onNext(ChatChunkGrpc chunk) {
                        try {
                            if (!chunk.getIsFinal()) {
                                emitter.send(SseEmitter.event().data(chunk.getToken()));
                            } else {
                                emitter.send(SseEmitter.event().name("done").data(""));
                                emitter.complete();
                            }
                        } catch (IOException e) {
                            log.error("SSE send failed: {}", e.getMessage());
                            emitter.completeWithError(e);
                        }
                    }

                    @Override
                    public void onError(Throwable t) {
                        log.error("Chat gRPC error: {}", t.getMessage());
                        emitter.completeWithError(t);
                    }

                    @Override
                    public void onCompleted() {
                        emitter.complete();
                    }
                });

            } catch (Exception e) {
                log.error("Chat controller error: {}", e.getMessage());
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }
}
