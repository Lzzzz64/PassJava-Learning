
import pytest

from unittest.mock import MagicMock

from langchain_core.runnables import RunnableLambda

from app.schemas.score import (
    ScoreEvaluation,
    ScoreDimension, ScoreRequest
)

from app.workflows.score_graph import create_score_graph


# ==========================================
# 1. 创建模拟评分结果
# ==========================================

def create_fake_evaluation(correctness_score=42):

    return ScoreEvaluation(
        correctness=ScoreDimension(
            score=correctness_score,
            reason="核心知识基本正确"
        ),
        completeness=ScoreDimension(
            score=18,
            reason="遗漏部分知识点"
        ),
        logic=ScoreDimension(
            score=12,
            reason="逻辑基本清楚"
        ),
        expression=ScoreDimension(
            score=6,
            reason="表达较为简略"
        ),
        strengths=[
            "正确说明数组和链表"
        ],
        weaknesses=[
            "没有说明扩容机制"
        ],
        missing_knowledge=[
            "负载因子",
            "扩容机制"
        ],
        suggestion="补充 HashMap 扩容机制",
        reference_response="HashMap 基于哈希表实现..."
    )


# ==========================================
# 2. 创建模拟 LLM
# ==========================================

def create_fake_llm(responses):

    response_index = {
        "count": 0
    }

    async def fake_model(prompt_value):

        index = response_index["count"]

        response_index["count"] += 1

        return responses[index]

    fake_llm = MagicMock()

    fake_llm.with_structured_output.return_value = (
        RunnableLambda(fake_model)
    )

    return fake_llm, response_index


# ==========================================
# 3. 测试正常评分
# ==========================================

@pytest.mark.asyncio
async def test_score_success():

    fake_evaluation = create_fake_evaluation(42)

    fake_llm, counter = create_fake_llm(
        [fake_evaluation]
    )

    graph = create_score_graph(fake_llm)

    result = await graph.ainvoke(
        {
            "request": ScoreRequest(
                question= "HashMap 的底层实现原理是什么？",
                reference_answer= "HashMap 基于哈希表实现...",
                user_answer= "HashMap 使用数组和链表..."
            ),
            "retry_count": 0,
            "validation_error": ""
        }
    )

    # 验证最终分数
    assert result["response"].total_score == 78

    # 验证只调用一次模型
    assert counter["count"] == 1

    # 验证工作流没有错误
    assert "error" not in result


# ==========================================
# 4. 测试评分失败后重新执行
# ==========================================

@pytest.mark.asyncio
async def test_score_retry():

    invalid_result = create_fake_evaluation(60)

    valid_result = create_fake_evaluation(42)

    fake_llm, counter = create_fake_llm(
        [
            invalid_result,
            valid_result
        ]
    )

    graph = create_score_graph(fake_llm)

    result = await graph.ainvoke(
        {
            "request": ScoreRequest(
                question= "HashMap 的底层实现原理是什么？",
                reference_answer= "HashMap 基于哈希表实现...",
                user_answer= "HashMap 使用数组和链表..."
            ),
            "retry_count": 0,
            "validation_error": ""
        }
    )

    # 第一次60分超过50分上限
    # 第二次返回42分，校验通过

    assert result["response"].total_score == 78

    # 一共调用两次模型
    assert counter["count"] == 2

    assert result["retry_count"] == 2

    assert "error" not in result


# ==========================================
# 5. 测试连续两次评分失败
# ==========================================

@pytest.mark.asyncio
async def test_score_retry_failed():

    invalid_result = create_fake_evaluation(60)

    fake_llm, counter = create_fake_llm(
        [
            invalid_result,
            invalid_result
        ]
    )

    graph = create_score_graph(fake_llm)

    result = await graph.ainvoke(
        {
            "request": ScoreRequest(
                question= "HashMap 的底层实现原理是什么？",
                reference_answer= "HashMap 基于哈希表实现...",
                user_answer= "HashMap 使用数组和链表..."
            ),
            "retry_count": 0,
            "validation_error": ""
        }
    )

    # 两次都不合格
    assert "error" in result

    # 最多调用两次模型
    assert counter["count"] == 2

    # 不应该生成最终评分报告
    assert "response" not in result
