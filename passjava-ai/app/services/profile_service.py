
from app.prompts.profile import profile_prompt

from app.schemas.profile import (
    ProfileRequest,
    ProfileResponse,
    UserProfile
)
import json

async def analyze_user_profile(
        request: ProfileRequest,
        llm
) -> ProfileResponse:

    # ======================================
    # 1. 获取用户历史数据
    # ======================================

    overview = request.overview.model_dump()

    knowledge_analysis = (
        request.knowledge_analysis.model_dump()
    )

    # ======================================
    # 2. 将结构化数据转换为json
    # ======================================

    overview_text = json.dumps(
        overview,
        ensure_ascii=False,
        indent=2
    )

    knowledge_text = json.dumps(
        knowledge_analysis,
        ensure_ascii=False,
        indent=2
    )

    # ======================================
    # 3. 构建结构化输出模型
    # ======================================

    structured_llm = llm.with_structured_output(
        UserProfile,
        method="function_calling"
    )

    # ======================================
    # 4. 构建 LangChain Chain
    # ======================================

    profile_chain = profile_prompt | structured_llm

    # ======================================
    # 5. 调用大模型
    # ======================================

    result: UserProfile = await profile_chain.ainvoke(
        {
            "overview": overview_text,
            "knowledge_analysis": knowledge_text
        }
    )

    # ======================================
    # 6. 组装最终响应
    # ======================================

    return ProfileResponse(
        profile=result,
        total_answers=request.overview.totalAnswers,
        average_score=request.overview.averageScore
    )
