
from app.prompts.score import score_prompt

from app.schemas.score import (
    ScoreRequest,
    ScoreEvaluation,
    ScoreResponse
)


MAX_SCORES = {
    "correctness": 50,
    "completeness": 25,
    "logic": 15,
    "expression": 10
}

# 执行答题评分
async def evaluate_answer(request: ScoreRequest, llm) -> ScoreResponse:
    structured_llm = llm.with_structured_output(
        ScoreEvaluation,
        method="function_calling"
    )

    score_chain = score_prompt | structured_llm
    result: ScoreEvaluation = await score_chain.ainvoke({
        "question": request.question,
        "reference_answer": request.reference_answer,
        "user_answer": request.user_answer
    })

    dimensions = {
        "correctness": result.correctness,
        "completeness": result.completeness,
        "logic": result.logic,
        "expression": result.expression
    }

    for name, dimension in dimensions.items():
        max_score = MAX_SCORES[name]
        if(dimension.score > max_score):
            raise ValueError(
                f"{name} 得分超过最大分值"
            )

    total_score = sum(
        item.score
        for item in dimensions.values()
    )

    return ScoreResponse(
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