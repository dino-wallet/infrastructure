from dto.document_dto import (
    ExtractDocumentDto,
    ExtractDocumentResultDto,
    ExtractedPolicyDataDto,
    PolicyTypeEnum,
)


class GrpcMapper:

    @staticmethod
    def to_extract_dto(request) -> ExtractDocumentDto:
        policy_type_map = {
            1: PolicyTypeEnum.AUTO,
            2: PolicyTypeEnum.HOME,
            3: PolicyTypeEnum.HEALTH,
            5: PolicyTypeEnum.TRAVEL,
            6: PolicyTypeEnum.PROFESSIONAL,
        }
        return ExtractDocumentDto(
            front_page_bytes=request.front_page_bytes,
            back_page_bytes=request.back_page_bytes if request.back_page_bytes else None,
            filename=request.filename,
            policy_type=policy_type_map.get(request.policy_type, PolicyTypeEnum.AUTO),
            user_id=request.user_id,
        )

    @staticmethod
    def to_grpc_response(result: ExtractDocumentResultDto):
        from google.protobuf import descriptor_pool
        return {
            "document_url": result.document_url,
            "anonymized_summary": result.anonymized_summary,
            "extracted": {
                "insurer_name": result.extracted.insurer_name,
                "policy_number": result.extracted.policy_number,
                "start_date_unix": _date_str_to_unix(result.extracted.start_date),
                "end_date_unix": _date_str_to_unix(result.extracted.end_date),
                "annual_premium_centimes": result.extracted.annual_premium_centimes,
                "franchise_centimes": result.extracted.franchise_centimes,
                "coverages": result.extracted.coverages,
                "exclusions": result.extracted.exclusions,
                "vehicle_brand": result.extracted.vehicle_brand or "",
                "vehicle_model": result.extracted.vehicle_model or "",
                "confidence_score": result.extracted.confidence_score,
            }
        }


def _date_str_to_unix(date_str: str) -> int:
    from datetime import datetime, timezone
    try:
        dt = datetime.strptime(date_str, "%Y-%m-%d").replace(tzinfo=timezone.utc)
        return int(dt.timestamp())
    except Exception:
        return 0
