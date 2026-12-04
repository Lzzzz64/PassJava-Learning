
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

    """
    AI 智能答题评分接口
    """

    try:

        # 从 FastAPI 应用中获取启动时创建的模型
        llm = http_request.app.state.llm

        # 调用评分业务逻辑
        result = await evaluate_answer(
            request=request,
            llm=llm
        )

        return result

    except ValueError as e:

        logger.exception("评分结果校验失败")

        raise HTTPException(
            status_code=502,
            detail="评分结果不符合要求，请稍后重试"
        ) from e

    except Exception as e:

        logger.exception("AI 答题评分失败")

        raise HTTPException(
            status_code=502,
            detail="AI 答题评分失败，请检查模型服务或稍后重试"
        ) from e
