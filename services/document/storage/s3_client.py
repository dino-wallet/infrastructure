import boto3
import uuid
import logging
from config import settings

logger = logging.getLogger(__name__)

_s3 = boto3.client(
    "s3",
    endpoint_url=settings.s3_endpoint,
    aws_access_key_id=settings.s3_access_key,
    aws_secret_access_key=settings.s3_secret_key,
    region_name="us-east-1",
)


async def ensure_bucket() -> None:
    try:
        _s3.head_bucket(Bucket=settings.s3_bucket)
    except Exception:
        _s3.create_bucket(Bucket=settings.s3_bucket)


async def upload(pdf_bytes: bytes, user_id: str, filename: str) -> str:
    key = f"{user_id}/{uuid.uuid4()}/{filename}"
    try:
        _s3.put_object(
            Bucket=settings.s3_bucket,
            Key=key,
            Body=pdf_bytes,
            ContentType="application/pdf",
        )
        return f"{settings.s3_endpoint}/{settings.s3_bucket}/{key}"
    except Exception as e:
        logger.error("S3 upload failed: %s", e)
        raise
