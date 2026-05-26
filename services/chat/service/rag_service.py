import re
import logging
from dto.chat_dto import PolicyDto

logger = logging.getLogger(__name__)

GUARANTEE_TITLES = [
    "Responsabilité Civile",
    "Tous Risques",
    "Vol et Incendie",
    "Bris de Glace",
    "Assistance",
    "Protection Juridique",
    "Dommages Corporels",
    "Tierce Collision",
]


async def search(query: str, policies: list[PolicyDto]) -> list[str]:
    chunks = []
    query_lower = query.lower()

    for policy in policies:
        if policy.anonymized_summary:
            relevant_sections = _extract_relevant_sections(query_lower, policy.anonymized_summary)
            chunks.extend(relevant_sections)

        for coverage in policy.coverages:
            if any(keyword in query_lower for keyword in _get_keywords(coverage.lower())):
                chunks.append(f"Garantie '{coverage}' incluse dans votre contrat {policy.insurer_name}")

    return chunks[:5]


def _extract_relevant_sections(query: str, summary: str) -> list[str]:
    sections = []
    paragraphs = summary.split("\n\n")
    for para in paragraphs:
        if len(para) > 20:
            para_lower = para.lower()
            query_words = query.split()
            if any(word in para_lower for word in query_words if len(word) > 3):
                sections.append(para[:500])
    return sections[:3]


def _get_keywords(coverage: str) -> list[str]:
    keywords = coverage.split()
    return [k for k in keywords if len(k) > 3]
