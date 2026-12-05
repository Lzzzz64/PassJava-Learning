
from app.schemas.score import (
    ScoreRequest,
    ScoreResponse
)


async def evaluate_answer(
        request: ScoreRequest,
        score_graph
) -> ScoreResponse:

    # 初始化工作流 State
    initial_state = {
        "request": request,
        "retry_count": 0,
        "validation_error": ""
    }

    # 执行 LangGraph 工作流
    result = await score_graph.ainvoke(
        initial_state
    )

    # 检查最终执行结果
    if result.get("error"):

        raise RuntimeError(
            result["error"]
        )

    # 返回评分结果
    return result["response"]
