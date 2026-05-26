import asyncio
import logging
import grpc
from concurrent import futures
from fastapi import FastAPI

app = FastAPI(title="document-service")
logger = logging.getLogger(__name__)


@app.get("/health")
async def health():
    return {"status": "UP", "service": "document-service"}


async def serve_grpc():
    from grpc_generated import document_pb2_grpc
    from grpc.document_handler import DocumentServicer

    server = grpc.aio.server()
    document_pb2_grpc.add_DocumentServiceGrpcServicer_to_server(DocumentServicer(), server)
    server.add_insecure_port("[::]:9086")
    await server.start()
    logger.info("gRPC server started on port 9086")
    await server.wait_for_termination()


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8086)
