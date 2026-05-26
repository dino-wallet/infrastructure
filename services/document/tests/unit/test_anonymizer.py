import pytest
from service.anonymizer import remove_pii


def test_anonymizer_removes_cin():
    text = "M. Dia EL K. CIN: EE412573 adresse Rabat"
    result = remove_pii(text, "AUTO")
    assert "EE412573" not in result
    assert "[ANONYMISÉ]" in result


def test_anonymizer_removes_phone():
    text = "Tél: 0661234567 contrat numéro WA-2024-001"
    result = remove_pii(text, "AUTO")
    assert "0661234567" not in result
    assert "WA-2024-001" in result


def test_anonymizer_keeps_policy_number():
    text = "Police N° WA-2024-XXXXX prime 4200 MAD"
    result = remove_pii(text, "AUTO")
    assert "4200 MAD" in result


def test_anonymizer_removes_plate():
    text = "Immatriculation: 123-A-45 véhicule Renault Clio"
    result = remove_pii(text, "AUTO")
    assert "123-A-45" not in result
    assert "Renault Clio" in result
