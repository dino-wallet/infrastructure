from dto.chat_dto import PolicyDto

LANGUAGE_INSTRUCTIONS = {
    "FR": "Réponds en français.",
    "AR": "أجب باللغة العربية.",
    "DARIJA": "Répondez en darija marocain (dialecte maghrébin).",
}


def build(policies: list[PolicyDto], relevant_chunks: list[str], language: str) -> str:
    parts = []

    for policy in policies:
        policy_info = f"""
Contrat: {policy.insurer_name}
Type: {policy.policy_type}
Numéro: {policy.policy_number or 'N/A'}
Garanties: {', '.join(policy.coverages) if policy.coverages else 'Non spécifiées'}
Exclusions: {', '.join(policy.exclusions) if policy.exclusions else 'Non spécifiées'}
"""
        parts.append(policy_info.strip())

    if relevant_chunks:
        parts.append("\nPassages pertinents des contrats:")
        parts.extend(relevant_chunks)

    lang_instruction = LANGUAGE_INSTRUCTIONS.get(language, LANGUAGE_INSTRUCTIONS["FR"])
    parts.append(f"\nInstruction de langue: {lang_instruction}")

    return "\n\n".join(parts)
