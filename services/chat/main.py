import logging
from fastapi import FastAPI

app = FastAPI(title="chat-service")
logger = logging.getLogger(__name__)


@app.get("/health")
async def health():
    return {"status": "UP", "service": "chat-service"}


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8087)
