import re

PII_PATTERNS_AUTO = {
    "nom_prenom": r"\b[A-Z][a-z]+ [A-Z][A-Z]+\b",
    "cin": r"\b[A-Z]{1,2}\d{5,6}\b",
    "adresse": r"\d+[,\s]+[Rr]ue\s+.{5,50}",
    "telephone": r"\b0[567]\d{8}\b",
    "immatriculation": r"\b\d{1,6}\s*[-–]\s*[A-Z]+\s*[-–]\s*\d{1,2}\b",
    "rib": r"\b\d{24}\b",
}


def remove_pii(text: str, policy_type: str) -> str:
    patterns = PII_PATTERNS_AUTO
    result = text
    for pattern in patterns.values():
        result = re.sub(pattern, "[ANONYMISÉ]", result)
    return result
