from dto.chat_dto import PolicyDto
from service.context_builder import build


def test_build_includes_policy_info():
    policies = [
        PolicyDto(
            id="pol-1",
            insurer_name="Wafa Assurance",
            policy_type="AUTO",
            policy_number="WA-001",
            coverages=["RC", "Vol"],
            exclusions=["DUI"],
        )
    ]
    context = build(policies=policies, relevant_chunks=[], language="FR")

    assert "Wafa Assurance" in context
    assert "RC" in context
    assert "DUI" in context


def test_build_includes_relevant_chunks():
    context = build(
        policies=[],
        relevant_chunks=["Le bris de glace est couvert jusqu'à 5000 MAD."],
        language="FR",
    )
    assert "5000 MAD" in context


def test_build_includes_language_instruction():
    context_fr = build(policies=[], relevant_chunks=[], language="FR")
    context_ar = build(policies=[], relevant_chunks=[], language="AR")
    assert "français" in context_fr
    assert "العربية" in context_ar
