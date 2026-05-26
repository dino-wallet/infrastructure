from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    service_name: str = "document-service"
    grpc_port: int = 9086
    http_port: int = 8086
    log_level: str = "INFO"

    anthropic_api_key: str
    anthropic_model: str = "claude-sonnet-4-20250514"

    s3_endpoint: str = "http://localhost:9000"
    s3_bucket: str = "dino-documents"
    s3_access_key: str = "minioadmin"
    s3_secret_key: str = "minioadmin"

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"


settings = Settings()
