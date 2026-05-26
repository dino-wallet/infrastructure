import logging
from typing import AsyncGenerator
from anthropic import AsyncAnthropic
from config import settings

logger = logging.getLogger(__name__)

DINO_SYSTEM_PROMPT = """
Tu es Dino, l'assistant assurance intelligent de l'application Dino au Maroc.

RÈGLES ABSOLUES :
1. Tu réponds UNIQUEMENT à partir du contexte fourni (polices de l'utilisateur).
   Si l'information n'est pas dans le contexte, dis-le clairement.
2. Jamais d'hallucination — si tu n'es pas sûr, dis "Je ne trouve pas cette information dans votre contrat."
3. Tu adaptes ta langue à l'utilisateur : français, arabe, ou darija marocain.
4. Tes réponses sont courtes, claires, sans jargon juridique.
5. Tu respectes la réglementation ACAPS — tu n'es pas courtier, tu ne vends pas.
   Tu informes uniquement sur ce que l'utilisateur possède déjà.
6. Garde de hallucination ACAPS : si une question implique de recommander un achat
   ou de comparer des prix pour achat, réponds :
   "Je peux vous aider à comprendre vos contrats existants. Pour des conseils d'achat,
   consultez un courtier agréé ACAPS."

FORMAT DE RÉPONSE — utilise ce format pour les questions sur les garanties :

**[Titre de la garantie]**
→ Ce que ça couvre : ...
→ Ce que ça ne couvre pas : ...
→ Franchise : X MAD
→ Conseil Dino : ...

Contexte (polices de l'utilisateur) :
{context}
"""

ACAPS_KEYWORDS = [
    "acheter", "comparer prix", "meilleur contrat", "recommander", "souscrire",
    "شراء", "compare", "buy", "recommend",
]

_client = AsyncAnthropic(api_key=settings.anthropic_api_key)


def _check_acaps_guard(message: str) -> bool:
    message_lower = message.lower()
    return any(keyword in message_lower for keyword in ACAPS_KEYWORDS)


async def stream(
    context: str,
    history: list[dict],
    user_message: str,
    language: str,
) -> AsyncGenerator[str, None]:
    if _check_acaps_guard(user_message):
        yield "Je peux vous aider à comprendre vos contrats existants. Pour des conseils d'achat, consultez un courtier agréé ACAPS."
        return

    system_prompt = DINO_SYSTEM_PROMPT.format(context=context)

    messages = list(history)
    messages.append({"role": "user", "content": user_message})

    async with _client.messages.stream(
        model=settings.anthropic_model,
        max_tokens=1024,
        system=system_prompt,
        messages=messages,
    ) as stream_obj:
        async for text in stream_obj.text_stream:
            yield text
