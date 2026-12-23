import logging

from fastapi import APIRouter, Request, HTTPException

from app.schemas.score import ScoreRequest, ScoreResponse
from app.services.score_service import evaluate_answer


logger = logging.getLogger(__name__)


router = APIRouter(
    prefix="/api/v1/score",
    tags=["AI 答题评分"]
)


@router.post("", response_model=ScoreResponse)
async def score_answer(
        request: ScoreRequest,
        http_request: Request
):
    guard = http_request.app.state.ai_concurrency_guard
    async with guard.acquire("advisor"):
        try:

            # 获取已经创建好的评分工作流
            score_graph = http_request.app.state.score_graph

            # 执行评分
            result = await evaluate_answer(
                request=request,
                score_graph=score_graph
            )

            return result

        except RuntimeError as e:

            logger.exception("评分工作流执行失败")

            raise HTTPException(
                status_code=502,
                detail="评分校验失败，请稍后重试"
            ) from e

        except Exception as e:

            logger.exception("AI 答题评分失败")

            raise HTTPException(
                status_code=502,
                detail="AI 答题评分失败，请检查模型服务或稍后重试"
            ) from e
