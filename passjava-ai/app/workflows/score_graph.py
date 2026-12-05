
from typing import TypedDict

from langgraph.graph import StateGraph, START, END

from app.prompts.score import score_prompt

from app.schemas.score import (
    ScoreRequest,
    ScoreEvaluation,
    ScoreResponse
)


# ==========================================
# 1. 定义评分工作流 State
# ==========================================

class ScoreState(TypedDict, total=False):

    request: ScoreRequest

    evaluation: ScoreEvaluation

    validation_error: str

    retry_count: int

    response: ScoreResponse

    error: str


# ==========================================
# 2. 定义评分维度最大分值
# ==========================================

MAX_SCORES = {
    "correctness": 50,
    "completeness": 25,
    "logic": 15,
    "expression": 10
}


# ==========================================
# 3. 评分节点
# ==========================================

def create_score_node(score_chain):

    async def score_node(state: ScoreState):

        print("\n========== 评分节点 ==========")

        request = state["request"]

        validation_error = state.get(
            "validation_error",
            ""
        )

        result: ScoreEvaluation = await score_chain.ainvoke(
            {
                "question": request.question,
                "reference_answer": request.reference_answer,
                "user_answer": request.user_answer,
                "validation_error": validation_error
            }
        )

        retry_count = state.get("retry_count", 0) + 1

        print("评分完成")
        print("当前评分次数：", retry_count)

        return {
            "evaluation": result,
            "retry_count": retry_count,
            "validation_error": ""
        }

    return score_node


# ==========================================
# 4. 评分校验节点
# ==========================================

def validate_node(state: ScoreState):

    print("\n========== 校验节点 ==========")

    evaluation = state["evaluation"]

    dimensions = {
        "correctness": evaluation.correctness,
        "completeness": evaluation.completeness,
        "logic": evaluation.logic,
        "expression": evaluation.expression
    }

    errors = []

    # 检查评分范围
    for name, dimension in dimensions.items():

        max_score = MAX_SCORES[name]

        if not 0 <= dimension.score <= max_score:

            errors.append(
                f"{name} 分数不合法，"
                f"当前分数：{dimension.score}，"
                f"最大分数：{max_score}"
            )

    # 检查评分理由
    for name, dimension in dimensions.items():

        if not dimension.reason.strip():

            errors.append(
                f"{name} 缺少评分理由"
            )

    # 检查分析内容
    if not evaluation.suggestion.strip():

        errors.append("缺少改进建议")

    if not evaluation.reference_response.strip():

        errors.append("缺少完整参考回答")

    if errors:

        error_message = "；".join(errors)

        print("校验失败：", error_message)

        return {
            "validation_error": error_message
        }

    print("校验通过")

    return {
        "validation_error": ""
    }


# ==========================================
# 5. 结果整理节点
# ==========================================

def format_node(state: ScoreState):

    print("\n========== 结果整理节点 ==========")

    result = state["evaluation"]

    total_score = (
            result.correctness.score
            + result.completeness.score
            + result.logic.score
            + result.expression.score
    )

    response = ScoreResponse(
        total_score=total_score,
        correctness=result.correctness,
        completeness=result.completeness,
        logic=result.logic,
        expression=result.expression,
        strengths=result.strengths,
        weaknesses=result.weaknesses,
        missing_knowledge=result.missing_knowledge,
        suggestion=result.suggestion,
        reference_response=result.reference_response
    )

    # print("最终得分：", total_score)
    print("最终结果：", response)

    return {
        "response": response
    }


# ==========================================
# 6. 失败处理节点
# ==========================================

def failed_node(state: ScoreState):

    print("\n========== 评分失败节点 ==========")

    error_message = state.get(
        "validation_error",
        "评分结果校验失败"
    )

    print("最终失败原因：", error_message)

    return {
        "error": error_message
    }


# ==========================================
# 7. 条件路由函数
# ==========================================

def route_after_validation(state: ScoreState):

    validation_error = state.get(
        "validation_error",
        ""
    )

    retry_count = state.get(
        "retry_count",
        0
    )

    # 校验通过
    if not validation_error:

        return "success"

    # 最多执行两次评分
    if retry_count < 2:

        return "retry"

    # 两次均失败
    return "failed"


# ==========================================
# 8. 创建并编译评分工作流
# ==========================================

def create_score_graph(llm):

    # 结构化输出
    structured_llm = llm.with_structured_output(
        ScoreEvaluation,
        method="function_calling"
    )

    # 构建评分 Chain
    score_chain = score_prompt | structured_llm

    # 创建 StateGraph
    workflow = StateGraph(ScoreState)

    # 注册节点
    workflow.add_node(
        "score",
        create_score_node(score_chain)
    )

    workflow.add_node(
        "validate",
        validate_node
    )

    workflow.add_node(
        "format",
        format_node
    )

    workflow.add_node(
        "failed",
        failed_node
    )

    # 固定边
    workflow.add_edge(START, "score")

    workflow.add_edge("score", "validate")

    workflow.add_edge("format", END)

    workflow.add_edge("failed", END)

    # 条件边
    workflow.add_conditional_edges(
        "validate",
        route_after_validation,
        {
            "success": "format",
            "retry": "score",
            "failed": "failed"
        }
    )

    # 编译工作流
    return workflow.compile()
