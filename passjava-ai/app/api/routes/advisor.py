
import logging

from fastapi import APIRouter, Request, HTTPException

from app.schemas.advisor import AdvisorRequest, AdvisorResponse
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

    async with guard.acquire("advisor"):
        try:
            return await chat_with_advisor(request=request, agent=agent)

        except Exception as e:

            logger.exception("AI 学习顾问执行失败")

            raise HTTPException(
                status_code=502,
                detail="AI 学习顾问执行失败，请稍后重试"
            ) from e