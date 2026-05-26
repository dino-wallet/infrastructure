import logging
from typing import AsyncGenerator
from dto.chat_dto import ChatRequestDto, ChatChunkDto
from service import rag_service, context_builder, claude_client
from storage import redis_client

logger = logging.getLogger(__name__)


async def chat_stream(dto: ChatRequestDto) -> AsyncGenerator[ChatChunkDto, None]:
    history = await redis_client.get_history(dto.conversation_id)

    relevant_chunks = await rag_service.search(
        query=dto.message,
        policies=dto.policies,
    )

    context = context_builder.build(
        policies=dto.policies,
        relevant_chunks=relevant_chunks,
        language=dto.language,
    )

    full_response = []
    async for token in claude_client.stream(
        context=context,
        history=history,
        user_message=dto.message,
        language=dto.language,
    ):
        full_response.append(token)
        yield ChatChunkDto(
            token=token,
            is_final=False,
            conversation_id=dto.conversation_id,
        )

    await redis_client.save_message(dto.conversation_id, dto.message, "user")
    await redis_client.save_message(dto.conversation_id, "".join(full_response), "assistant")

    yield ChatChunkDto(token="", is_final=True, conversation_id=dto.conversation_id)
