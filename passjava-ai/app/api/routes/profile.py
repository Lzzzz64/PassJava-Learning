import time
import logging

from fastapi import APIRouter, Request, HTTPException

from app.schemas.profile import (
    ProfileRequest,
    ProfileResponse
)

from app.services.profile_service import analyze_user_profile


logger = logging.getLogger(__name__)


router = APIRouter(
    prefix="/api/v1/profile",
    tags=["AI 用户画像"]
)


@router.post("", response_model=ProfileResponse)
async def generate_profile(
        request: ProfileRequest,
        http_request: Request
):

    start = time.perf_counter()

    logger.info("开始生成用户画像")
    try:

        # 获取启动时初始化的大模型
        llm = http_request.app.state.llm

        # 执行用户画像分析
        result = await analyze_user_profile(
            request=request,
            llm=llm
        )

        elapsed = time.perf_counter() - start

        logger.info(
            "用户画像生成完成，耗时 %.2f 秒",
            elapsed
        )

        return result

    except Exception as e:

        logger.exception("AI 用户画像分析失败")

        raise HTTPException(
            status_code=502,
            detail="AI 用户画像分析失败，请检查模型服务或稍后重试"
        ) from e
