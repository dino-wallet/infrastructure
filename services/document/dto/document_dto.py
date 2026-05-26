from pydantic import BaseModel
from enum import Enum


class PolicyTypeEnum(str, Enum):
    AUTO = "AUTO"
    HOME = "HOME"
    HEALTH = "HEALTH"
    TRAVEL = "TRAVEL"
    LIFE = "LIFE"
    PROFESSIONAL = "PROFESSIONAL"


class ExtractDocumentDto(BaseModel):
    front_page_bytes: bytes
    back_page_bytes: bytes | None = None
    filename: str
    policy_type: PolicyTypeEnum
    user_id: str


class ExtractedPolicyDataDto(BaseModel):
    insurer_name: str
    insurer_logo_url: str | None = None
    policy_type: PolicyTypeEnum
    policy_number: str
    start_date: str
    end_date: str
    annual_premium_centimes: int
    franchise_centimes: int
    coverages: list[str]
    exclusions: list[str]
    vehicle_brand: str | None = None
    vehicle_model: str | None = None
    vehicle_plate: str | None = None
    confidence_score: float


class ExtractDocumentResultDto(BaseModel):
    document_url: str
    anonymized_summary: str
    extracted: ExtractedPolicyDataDto
