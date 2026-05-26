import logging
from dto.document_dto import ExtractDocumentDto, ExtractDocumentResultDto
from service import pdf_extractor, anonymizer, claude_extractor
from storage import s3_client

logger = logging.getLogger(__name__)


async def extract_document(dto: ExtractDocumentDto) -> ExtractDocumentResultDto:
    raw_text = await pdf_extractor.extract_text(dto.front_page_bytes, dto.back_page_bytes)

    anonymized_text = anonymizer.remove_pii(raw_text, dto.policy_type.value)

    document_url = await s3_client.upload(dto.front_page_bytes, dto.user_id, dto.filename)

    extracted = await claude_extractor.extract(anonymized_text, dto.policy_type.value)

    return ExtractDocumentResultDto(
        document_url=document_url,
        anonymized_summary=anonymized_text,
        extracted=extracted,
    )
