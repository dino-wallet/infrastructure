# document-service — Dino

PDF extraction service — reads insurance contracts, removes PII, extracts structured data via Claude AI.

## Responsibilities
- Extract text from PDF contracts (pdfplumber + OCR fallback)
- Anonymize PII before sending to Claude (CNDP compliance)
- Call Claude API to extract structured policy data
- Store anonymized PDF on S3/MinIO

## Tech Stack
- Python 3.12 / FastAPI
- gRPC (port 9086)
- Claude API (Anthropic)
- S3/MinIO for document storage

## gRPC API

| RPC | Request | Response | Description |
|-----|---------|----------|-------------|
| ExtractDocument | ExtractDocumentRequestGrpc | ExtractDocumentResponseGrpc | Extract policy data from PDF |

## Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| ANTHROPIC_API_KEY | yes | — | Anthropic API key |
| S3_ENDPOINT | yes | — | MinIO/S3 endpoint |
| S3_ACCESS_KEY | yes | — | S3 access key |
| S3_SECRET_KEY | yes | — | S3 secret key |
| S3_BUCKET | no | dino-documents | S3 bucket name |

## Local Development

```bash
cp .env.example .env  # fill in your keys
pip install -r requirements.txt
uvicorn main:app --reload --port 8086
```

## Testing

```bash
pytest tests/unit -v
pytest tests/integration -v
```

## Health Check

`GET http://localhost:8086/health`
