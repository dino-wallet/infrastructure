import json
import logging
from anthropic import AsyncAnthropic
from config import settings
from dto.document_dto import ExtractedPolicyDataDto, PolicyTypeEnum

logger = logging.getLogger(__name__)

AUTO_EXTRACTION_PROMPT = """
Tu es un expert en assurance automobile marocaine.
Extrait les informations suivantes du contrat d'assurance auto ci-dessous.
Réponds UNIQUEMENT en JSON valide, sans texte avant ou après.
Les données personnelles ont déjà été anonymisées.

Schéma JSON attendu:
{
  "insurer_name": "string — nom de la compagnie (ex: Wafa Assurance)",
  "policy_number": "string — numéro de police/contrat",
  "start_date": "YYYY-MM-DD",
  "end_date": "YYYY-MM-DD",
  "annual_premium_centimes": integer,
  "franchise_centimes": integer,
  "coverages": ["liste des garanties couvertes"],
  "exclusions": ["liste des exclusions importantes"],
  "vehicle_brand": "string ou null",
  "vehicle_model": "string ou null",
  "confidence_score": float entre 0 et 1
}

Contrat:
{document_text}
"""

_client = AsyncAnthropic(api_key=settings.anthropic_api_key)


async def extract(text: str, policy_type: str) -> ExtractedPolicyDataDto:
    prompt = AUTO_EXTRACTION_PROMPT.format(document_text=text)

    try:
        message = await _client.messages.create(
            model=settings.anthropic_model,
            max_tokens=2048,
            messages=[{"role": "user", "content": prompt}],
        )

        raw = message.content[0].text.strip()
        if raw.startswith("```"):
            raw = raw.split("```")[1]
            if raw.startswith("json"):
                raw = raw[4:]

        data = json.loads(raw)

        return ExtractedPolicyDataDto(
            insurer_name=data.get("insurer_name", ""),
            policy_type=PolicyTypeEnum(policy_type),
            policy_number=data.get("policy_number", ""),
            start_date=data.get("start_date", ""),
            end_date=data.get("end_date", ""),
            annual_premium_centimes=int(data.get("annual_premium_centimes", 0)),
            franchise_centimes=int(data.get("franchise_centimes", 0)),
            coverages=data.get("coverages", []),
            exclusions=data.get("exclusions", []),
            vehicle_brand=data.get("vehicle_brand"),
            vehicle_model=data.get("vehicle_model"),
            confidence_score=float(data.get("confidence_score", 0.0)),
        )
    except Exception as e:
        logger.error("Claude extraction failed: %s", e)
        raise
