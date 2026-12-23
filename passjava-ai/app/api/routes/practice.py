
import logging

from fastapi import APIRouter, HTTPException, Request

from app.schemas.practice import (
    PracticeRequest,
    PracticeResponse
)

from app.services.practice_service import (
    generate_practice,
    KnowledgeNotFoundError,
    PracticeValidationError
)


logger = logging.getLogger(__name__)


router = APIRouter(
    prefix="/api/v1/practice",
    tags=["AI 个性化专项练习"]
)


@router.post("", response_model=PracticeResponse)
async def generate_questions(
        request: PracticeRequest,
        http_request: Request
):
    guard = http_request.app.state.ai_concurrency_guard
    async with guard.acquire("advisor"):
        try:

            llm = http_request.app.state.llm

            result = await generate_practice(
                request=request,
                llm=llm
            )

            return result

        except KnowledgeNotFoundError as e:

            raise HTTPException(
                status_code=422,
                detail=str(e)
            ) from e

        except PracticeValidationError as e:

            logger.exception("AI 出题结果校验失败")

            raise HTTPException(
                status_code=502,
                detail="AI 生成的题目不符合要求，请重新生成"
            ) from e

        except Exception as e:

            logger.exception("AI 个性化出题失败")

            raise HTTPException(
                status_code=502,
                detail="AI 出题失败，请检查模型服务和知识库"
            ) from e
