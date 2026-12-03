from fastapi import APIRouter, Request, HTTPException

from app.schemas.chat import ChatRequest, ChatResponse
from app.core.config import settings

router = APIRouter(
    prefix="/api/v1/chat",
    tags=["AI 对话"]
)

@router.post("",response_model=ChatResponse)
async def chat(request: ChatRequest, http_request: Request):
    llm = http_request.app.state.llm

    try:
        result = await llm.ainvoke(request.message)
        answer = result.content

        return ChatResponse(
            answer=str(answer),
            model=settings.LLM_MODEL
        )

    except Exception:
        import logging
        logging.exception("AI 模型调用失败")

        raise HTTPException(
            status_code=502,
            detail="大模型调用失败，请检查模型服务配置或稍后重试"
        )