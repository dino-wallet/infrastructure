# chat-service — Dino

RAG + streaming chat assistant — answers questions about user's insurance policies using Claude AI.

## Responsibilities
- RAG search across user's policy anonymized summaries
- Streaming Claude responses token by token
- Conversation history in Redis (TTL 24h)
- ACAPS compliance guard (no selling/comparing advice)

## Tech Stack
- Python 3.12 / FastAPI
- gRPC server streaming (port 9087)
- Claude API (Anthropic)
- Redis for conversation history

## gRPC API

| RPC | Request | Response | Description |
|-----|---------|----------|-------------|
| Chat | ChatRequestGrpc | stream ChatChunkGrpc | Streaming chat response |

## Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| ANTHROPIC_API_KEY | yes | — | Anthropic API key |
| REDIS_HOST | no | localhost | Redis hostname |
| REDIS_PORT | no | 6379 | Redis port |

## Testing

```bash
pytest tests/unit -v
```

## Health Check

`GET http://localhost:8087/health`
