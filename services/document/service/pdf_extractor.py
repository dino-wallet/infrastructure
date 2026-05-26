import io
import pdfplumber
import logging

logger = logging.getLogger(__name__)


async def extract_text(front_page_bytes: bytes, back_page_bytes: bytes | None = None) -> str:
    text_parts = []

    try:
        with pdfplumber.open(io.BytesIO(front_page_bytes)) as pdf:
            for page in pdf.pages:
                page_text = page.extract_text()
                if page_text:
                    text_parts.append(page_text)
    except Exception as e:
        logger.warning("pdfplumber failed for front page: %s, trying OCR fallback", e)
        text_parts.append(await _ocr_fallback(front_page_bytes))

    if back_page_bytes:
        try:
            with pdfplumber.open(io.BytesIO(back_page_bytes)) as pdf:
                for page in pdf.pages:
                    page_text = page.extract_text()
                    if page_text:
                        text_parts.append(page_text)
        except Exception as e:
            logger.warning("pdfplumber failed for back page: %s", e)

    return "\n\n".join(text_parts)


async def _ocr_fallback(pdf_bytes: bytes) -> str:
    try:
        import pytesseract
        from PIL import Image
        import fitz  # PyMuPDF

        doc = fitz.open(stream=pdf_bytes, filetype="pdf")
        texts = []
        for page in doc:
            pix = page.get_pixmap(dpi=300)
            img = Image.frombytes("RGB", [pix.width, pix.height], pix.samples)
            text = pytesseract.image_to_string(img, lang="fra+ara")
            texts.append(text)
        return "\n".join(texts)
    except Exception as e:
        logger.error("OCR fallback failed: %s", e)
        return ""
