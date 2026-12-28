
import logging

from fastapi import APIRouter, Request, HTTPException

from app.schemas.advisor import AdvisorRequest, AdvisorResponse
from app.services.advisor_memory_service import HistoryRequiredError, MemoryUnavailableError
from app.services.advisor_service import chat_with_advisor

logger = logging.getLogger(__name__)

router = APIRouter(
    prefix="/api/v1/advisor",
    tags=["AI 学习顾问"]
)

@router.post("",response_model=AdvisorResponse)
async def chat(request: AdvisorRequest, http_request: Request):
    agent = http_request.app.state.agent
    guard = http_request.app.state.ai_concurrency_guard
    checkpointer = http_request.app.state.checkpointer

    try:

        async with guard.acquire("advisor"):

            return await chat_with_advisor(
                request=request,
                agent=agent,
                checkpointer=checkpointer
            )

    except HistoryRequiredError as exc:

        raise HTTPException(
            status_code=409,
            detail={
                "code": "HISTORY_REQUIRED",
                "message": "会话记忆已过期或尚未创建，请提供历史消息"
            }
        ) from exc

    except MemoryUnavailableError as exc:

        raise HTTPException(
            status_code=503,
            detail={
                "code": "MEMORY_UNAVAILABLE",
                "message": "AI会话记忆服务暂不可用"
            }
        ) from exc