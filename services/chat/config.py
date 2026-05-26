from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    service_name: str = "chat-service"
    grpc_port: int = 9087
    http_port: int = 8087
    log_level: str = "INFO"

    anthropic_api_key: str
    anthropic_model: str = "claude-sonnet-4-20250514"

    redis_host: str = "localhost"
    redis_port: int = 6379
    redis_ttl_seconds: int = 86400

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"


settings = Settings()
