import pytest
from unittest.mock import AsyncMock, patch
from dto.document_dto import ExtractDocumentDto, ExtractedPolicyDataDto, PolicyTypeEnum


@pytest.mark.asyncio
async def test_extract_document_returns_structured_data():
    dto = ExtractDocumentDto(
        front_page_bytes=b"fake pdf content",
        policy_type=PolicyTypeEnum.AUTO,
        user_id="usr_test",
        filename="wafa_auto.pdf",
    )

    mock_extracted = ExtractedPolicyDataDto(
        insurer_name="Wafa Assurance",
        policy_type=PolicyTypeEnum.AUTO,
        policy_number="WA-2024-001",
        start_date="2024-03-15",
        end_date="2025-03-15",
        annual_premium_centimes=420000,
        franchise_centimes=200000,
        coverages=["RC", "Vol"],
        exclusions=["DUI"],
        confidence_score=0.95,
    )

    with patch("service.pdf_extractor.extract_text", new_callable=AsyncMock) as mock_extract, \
         patch("service.claude_extractor.extract", new_callable=AsyncMock) as mock_claude, \
         patch("storage.s3_client.upload", new_callable=AsyncMock) as mock_upload:

        mock_extract.return_value = "texte anonymisé du contrat"
        mock_claude.return_value = mock_extracted
        mock_upload.return_value = "http://minio/dino-documents/usr_test/uuid/wafa_auto.pdf"

        from service.document_service import extract_document
        result = await extract_document(dto)

        assert result.extracted.insurer_name == "Wafa Assurance"
        assert result.extracted.confidence_score >= 0.9
        assert result.document_url.startswith("http://")


@pytest.mark.asyncio
async def test_extract_document_calls_anonymizer():
    from service import anonymizer

    text = "M. JEAN DUPONT CIN: AB12345 Tél: 0661234567 police WA-001"
    result = anonymizer.remove_pii(text, "AUTO")
    assert "AB12345" not in result
    assert "0661234567" not in result
    assert "WA-001" in result
