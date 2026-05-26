from pydantic import BaseModel


class PolicyDto(BaseModel):
    id: str
    insurer_name: str
    policy_type: str
    policy_number: str | None = None
    end_date_unix: int | None = None
    coverages: list[str] = []
    exclusions: list[str] = []
    anonymized_summary: str | None = None


class ChatRequestDto(BaseModel):
    conversation_id: str
    user_id: str
    message: str
    language: str
    policies: list[PolicyDto]


class ChatChunkDto(BaseModel):
    token: str
    is_final: bool
    conversation_id: str
