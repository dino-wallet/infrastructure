from service.claude_client import _check_acaps_guard


def test_acaps_guard_triggers_on_buy():
    assert _check_acaps_guard("Je veux acheter une assurance auto") is True


def test_acaps_guard_triggers_on_compare():
    assert _check_acaps_guard("Comparer prix Wafa vs Allianz") is True


def test_acaps_guard_does_not_trigger_on_info():
    assert _check_acaps_guard("Est-ce que mon auto couvre le bris de glace?") is False


def test_acaps_guard_does_not_trigger_on_claim():
    assert _check_acaps_guard("Comment faire une déclaration de sinistre?") is False
