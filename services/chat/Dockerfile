FROM python:3.12-slim AS builder
WORKDIR /app
RUN pip install uv
COPY requirements.txt .
RUN uv pip install --system -r requirements.txt

FROM python:3.12-slim AS runtime
WORKDIR /app
RUN groupadd -r dino && useradd -r -g dino dino
COPY --from=builder /usr/local/lib/python3.12 /usr/local/lib/python3.12
COPY --from=builder /usr/local/bin /usr/local/bin
COPY . .
RUN chown -R dino:dino /app
USER dino
EXPOSE 8087 9087
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
  CMD python -c "import httpx; httpx.get('http://localhost:8087/health').raise_for_status()" || exit 1
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8087", "--workers", "2"]
