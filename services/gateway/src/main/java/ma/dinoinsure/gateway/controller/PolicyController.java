package ma.dinoinsure.gateway.controller;

import com.google.protobuf.ByteString;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.common.v1.PolicyType;
import ma.dinoinsure.document.v1.DocumentServiceGrpcGrpc;
import ma.dinoinsure.document.v1.ExtractDocumentRequestGrpc;
import ma.dinoinsure.gateway.dto.rest.PolicyRestResponse;
import ma.dinoinsure.gateway.mapper.PolicyRestMapper;
import ma.dinoinsure.gateway.notification.NotificationPublisher;
import ma.dinoinsure.policy.v1.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/policies")
@RequiredArgsConstructor
@Slf4j
public class PolicyController {

    private final DocumentServiceGrpcGrpc.DocumentServiceGrpcBlockingStub documentStub;
    private final PolicyServiceGrpcGrpc.PolicyServiceGrpcBlockingStub policyStub;
    private final PolicyRestMapper mapper;
    private final NotificationPublisher notificationPublisher;

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<PolicyRestResponse> uploadPolicy(
            @RequestParam("frontPage") MultipartFile frontPage,
            @RequestParam(value = "backPage", required = false) MultipartFile backPage,
            @RequestParam("policyType") String policyType,
            HttpServletRequest request) throws IOException {

        String userId = (String) request.getAttribute("userId");

        var extractRequest = ExtractDocumentRequestGrpc.newBuilder()
                .setFrontPageBytes(ByteString.copyFrom(frontPage.getBytes()))
                .setFilename(frontPage.getOriginalFilename())
                .setPolicyType(PolicyType.POLICY_TYPE_AUTO)
                .setUserId(userId);

        if (backPage != null && !backPage.isEmpty()) {
            extractRequest.setBackPageBytes(ByteString.copyFrom(backPage.getBytes()));
        }

        var extractResponse = documentStub.extractDocument(extractRequest.build());

        var createRequest = CreatePolicyRequestGrpc.newBuilder()
                .setUserId(userId)
                .setInsurerName(extractResponse.getExtracted().getInsurerName())
                .setPolicyType(extractResponse.getExtracted().getPolicyType())
                .setPolicyNumber(extractResponse.getExtracted().getPolicyNumber())
                .setStartDateUnix(extractResponse.getExtracted().getStartDateUnix())
                .setEndDateUnix(extractResponse.getExtracted().getEndDateUnix())
                .setAnnualPremium(extractResponse.getExtracted().getAnnualPremium())
                .setFranchise(extractResponse.getExtracted().getFranchise())
                .addAllCoverages(extractResponse.getExtracted().getCoveragesList())
                .addAllExclusions(extractResponse.getExtracted().getExclusionsList())
                .setDocumentUrl(extractResponse.getDocumentUrl())
                .setAnonymizedSummary(extractResponse.getAnonymizedSummary())
                .setVehicleBrand(extractResponse.getExtracted().getVehicleBrand())
                .setVehicleModel(extractResponse.getExtracted().getVehicleModel())
                .setVehiclePlate(extractResponse.getExtracted().getVehiclePlate())
                .build();

        var policyResponse = policyStub.createPolicy(createRequest);

        notificationPublisher.push(
                userId,
                "Police ajoutée",
                policyResponse.getInsurerName() + " — " + policyResponse.getPolicyType().name(),
                Map.of("policyId", policyResponse.getId(), "screen", "wallet")
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toRestResponse(policyResponse));
    }

    @GetMapping
    public ResponseEntity<List<PolicyRestResponse>> getUserPolicies(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");

        var response = policyStub.getUserPolicies(
                GetUserPoliciesRequestGrpc.newBuilder().setUserId(userId).build()
        );

        List<PolicyRestResponse> policies = response.getPoliciesList()
                .stream()
                .map(mapper::toRestResponse)
                .toList();

        return ResponseEntity.ok(policies);
    }

    @GetMapping("/{policyId}")
    public ResponseEntity<PolicyRestResponse> getPolicy(
            @PathVariable String policyId,
            HttpServletRequest request) {

        String userId = (String) request.getAttribute("userId");

        var response = policyStub.getPolicy(
                GetPolicyRequestGrpc.newBuilder()
                        .setPolicyId(policyId)
                        .setUserId(userId)
                        .build()
        );

        return ResponseEntity.ok(mapper.toRestResponse(response));
    }

    @PutMapping("/{policyId}")
    public ResponseEntity<PolicyRestResponse> updatePolicy(
            @PathVariable String policyId,
            @RequestBody UpdatePolicyRequestGrpc updateRequest,
            HttpServletRequest request) {

        String userId = (String) request.getAttribute("userId");

        var response = policyStub.updatePolicy(
                UpdatePolicyRequestGrpc.newBuilder()
                        .setPolicyId(policyId)
                        .setUserId(userId)
                        .mergeFrom(updateRequest)
                        .build()
        );

        return ResponseEntity.ok(mapper.toRestResponse(response));
    }

    @DeleteMapping("/{policyId}")
    public ResponseEntity<Void> deletePolicy(
            @PathVariable String policyId,
            HttpServletRequest request) {

        String userId = (String) request.getAttribute("userId");

        policyStub.deletePolicy(
                DeletePolicyRequestGrpc.newBuilder()
                        .setPolicyId(policyId)
                        .setUserId(userId)
                        .build()
        );

        return ResponseEntity.noContent().build();
    }
}
