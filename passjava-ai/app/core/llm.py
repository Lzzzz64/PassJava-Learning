from langchain_openai import ChatOpenAI

from app.core.config import settings


def create_llm() -> ChatOpenAI:

    """
    创建大模型实例
    """

    llm = ChatOpenAI(
        model=settings.LLM_MODEL,

        api_key=settings.LLM_API_KEY.get_secret_value(),

        base_url=settings.LLM_BASE_URL,

        temperature=settings.LLM_TEMPERATURE,

        timeout=60,

        max_retries=2
    )

    return llm