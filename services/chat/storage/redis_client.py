import json
import logging
import redis.asyncio as redis
from config import settings

logger = logging.getLogger(__name__)

_redis: redis.Redis | None = None


def get_client() -> redis.Redis:
    global _redis
    if _redis is None:
        _redis = redis.Redis(host=settings.redis_host, port=settings.redis_port, decode_responses=True)
    return _redis


async def get_history(conversation_id: str) -> list[dict]:
    client = get_client()
    try:
        raw = await client.get(f"chat:history:{conversation_id}")
        if raw:
            return json.loads(raw)
    except Exception as e:
        logger.warning("Redis get_history failed: %s", e)
    return []


async def save_message(conversation_id: str, content: str, role: str) -> None:
    client = get_client()
    try:
        history = await get_history(conversation_id)
        history.append({"role": role, "content": content})
        await client.setex(
            f"chat:history:{conversation_id}",
            settings.redis_ttl_seconds,
            json.dumps(history),
        )
    except Exception as e:
        logger.warning("Redis save_message failed: %s", e)
