import logging
from dto.document_dto import ExtractDocumentDto, PolicyTypeEnum
from mapper.grpc_mapper import GrpcMapper
from service.document_service import extract_document

logger = logging.getLogger(__name__)


class DocumentServicer:
    async def ExtractDocument(self, request, context):
        try:
            dto = GrpcMapper.to_extract_dto(request)
            result = await extract_document(dto)
            return GrpcMapper.to_grpc_response(result)
        except Exception as e:
            logger.error("ExtractDocument error: %s", e)
            import grpc
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details(str(e))
            return None
