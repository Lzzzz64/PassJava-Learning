
import pytest

from unittest.mock import AsyncMock, MagicMock

from app.schemas.score import (
    ScoreRequest,
    ScoreEvaluation,
    ScoreDimension
)

from app.services.score_service import evaluate_answer
from langchain_core.runnables import RunnableLambda

@pytest.mark.asyncio
async def test_evaluate_answer():

    # 1. 构造模拟的 LLM 结构化输出
    fake_result = ScoreEvaluation(
        correctness=ScoreDimension(
            score=42,
            reason="核心知识基本正确"
        ),
        completeness=ScoreDimension(
            score=18,
            reason="遗漏扩容机制"
        ),
        logic=ScoreDimension(
            score=12,
            reason="逻辑基本清楚"
        ),
        expression=ScoreDimension(
            score=6,
            reason="表达较为简略"
        ),
        strengths=["正确说明数组和链表"],
        weaknesses=["没有说明扩容机制"],
        missing_knowledge=["负载因子", "扩容机制"],
        suggestion="补充 HashMap 扩容机制",
        reference_response="HashMap 基于哈希表实现..."
    )

    # 2. 模拟结构化模型
    # 将 Python 函数包装成 LangChain Runnable
    fake_structured_llm = RunnableLambda(
        lambda _: fake_result
    )

    # 模拟 LLM
    fake_llm = MagicMock()

    # with_structured_output 返回 Runnable 对象
    fake_llm.with_structured_output.return_value = (
        fake_structured_llm
    )

    # 3. 构造请求
    request = ScoreRequest(
        question="HashMap 的底层实现原理是什么？",
        reference_answer="HashMap 基于哈希表实现...",
        user_answer="HashMap 底层使用数组和链表..."
    )

    # 4. 执行评分
    result = await evaluate_answer(
        request=request,
        llm=fake_llm
    )

    # 5. 验证结果
    assert result.total_score == 78

    assert result.correctness.score == 42

    assert result.completeness.score == 18

    assert result.logic.score == 12

    assert result.expression.score == 6

    assert "负载因子" in result.missing_knowledge

    # 验证确实调用了结构化输出
    fake_llm.with_structured_output.assert_called_once()


@pytest.mark.asyncio
async def test_score_exceeds_maximum():

    fake_result = ScoreEvaluation(
        correctness=ScoreDimension(
            score=60,
            reason="测试超出上限"
        ),
        completeness=ScoreDimension(
            score=18,
            reason="测试"
        ),
        logic=ScoreDimension(
            score=12,
            reason="测试"
        ),
        expression=ScoreDimension(
            score=6,
            reason="测试"
        ),
        strengths=[],
        weaknesses=[],
        missing_knowledge=[],
        suggestion="测试",
        reference_response="测试"
    )

    fake_structured_llm = RunnableLambda(
        lambda _: fake_result
    )

    fake_llm = MagicMock()

    fake_llm.with_structured_output.return_value = (
        fake_structured_llm
    )

    request = ScoreRequest(
        question="测试问题",
        reference_answer="测试参考答案",
        user_answer="测试用户答案"
    )

    with pytest.raises(ValueError):

        await evaluate_answer(
            request=request,
            llm=fake_llm
        )
