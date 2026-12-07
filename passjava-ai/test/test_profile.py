
import pytest

from unittest.mock import MagicMock

from langchain_core.runnables import RunnableLambda

from app.schemas.profile import (
    ProfileRequest,
    UserProfile
)

from app.services.profile_service import analyze_user_profile


# ==========================================
# 1. 构造模拟用户画像
# ==========================================

def create_fake_profile():

    return UserProfile(
        overall_level="intermediate",

        overall_analysis="用户具备一定的 Java 后端基础。",

        strengths=[
            {
                "name": "核心知识正确性",
                "description": "能够理解多数基础技术概念。"
            }
        ],

        weaknesses=[
            {
                "knowledge": "HashMap 扩容机制",
                "reason": "该知识点多次出现。",
                "priority": "high"
            }
        ],

        learning_suggestions=[
            {
                "knowledge": "HashMap 扩容机制",
                "reason": "该知识点需要重点巩固。",
                "action": "学习扩容条件和数据迁移过程。"
            }
        ],

        summary="建议优先加强 Java 集合底层原理。"
    )


# ==========================================
# 2. 测试用户画像分析
# ==========================================

@pytest.mark.asyncio
async def test_analyze_user_profile():

    fake_result = create_fake_profile()

    # 模拟结构化 LLM
    async def fake_model(prompt_value):

        return fake_result

    fake_llm = MagicMock()

    fake_llm.with_structured_output.return_value = (
        RunnableLambda(fake_model)
    )

    # 构造请求
    request = ProfileRequest(
        overview={
            "totalAnswers": 20,
            "averageScore": 76.5,
            "highestScore": 96,
            "lowestScore": 42,
            "correctnessRate": 82,
            "completenessRate": 75,
            "logicRate": 80,
            "expressionRate": 68
        },

        knowledge_analysis={
            "totalKnowledgePoints": 1,
            "knowledgePoints": [
                {
                    "knowledge": "HashMap 扩容机制",
                    "occurrenceCount": 5,
                    "questionCount": 3,
                    "lastOccurrenceTime": "2026-12-05T14:30:00"
                }
            ]
        }
    )

    # 执行画像分析
    result = await analyze_user_profile(
        request=request,
        llm=fake_llm
    )

    # 验证返回结果
    assert result.total_answers == 20

    assert result.average_score == 76.5

    assert result.profile.overall_level == "intermediate"

    assert len(result.profile.weaknesses) == 1

    assert (
            result.profile.weaknesses[0].knowledge
            == "HashMap 扩容机制"
    )

    assert (
            result.profile.weaknesses[0].priority
            == "high"
    )

    # 验证结构化输出被调用
    fake_llm.with_structured_output.assert_called_once()
