
from pydantic import BaseModel, Field, ConfigDict
from typing import List


# ==========================================
# 1. 用户提交的评分请求
# ==========================================
class ScoreRequest(BaseModel):
    question: str = Field(
        ...,
        min_length=1,
        max_length=2000,
        description="面试题目"
    )

    reference_answer: str = Field(
        ...,
        min_length=1,
        max_length=5000,
        description="参考答案"
    )

    user_answer: str = Field(
        ...,
        min_length=1,
        max_length=5000,
        description="用户回答"
    )
# ==========================================
# 2. 单个评分维度
# ==========================================
class ScoreDimension(BaseModel):
    score: int = Field(
        ...,
        ge=0,
        description="该维度的评分"
    )

    reason: str = Field(
        ...,
        description="该维度的评分理由"
    )

# ==========================================
# 3. AI 评分结果
# ==========================================
class ScoreEvaluation(BaseModel):
    model_config = ConfigDict(extra="forbid")

    correctness: ScoreDimension = Field(
        ...,
        description="核心知识正确性，满分50分"
    )

    completeness: ScoreDimension = Field(
        ...,
        description="知识点完整性，满分25分"
    )

    logic: ScoreDimension = Field(
        ...,
        description="原理理解与逻辑，满分25分"
    )

    expression: ScoreDimension = Field(
        ...,
        description="表达清晰度，满分10分"
    )

    strengths: list[str] = Field(
        ...,
        description="用户回答正确或表现良好的地方"
    )

    weaknesses: list[str] = Field(
        ...,
        description="用户回答存在的问题或不足之处"
    )

    missing_knowledge: list[str] = Field(
        ...,
        description="用户回答中没有涉及的关键知识点"
    )

    suggestion: str = Field(
        ...,
        description="针对用户回答的改进建议"
    )

    reference_response: str = Field(
        ...,
        description="建议用户采用的完整回答"
    )
# ==========================================
# 4. 最终返回给用户的响应
# ==========================================
class ScoreResponse(BaseModel):
    total_score: int = Field(
        ...,
        ge=0,
        le=100,
        description="综合得分，满分100分"
    )

    correctness: ScoreDimension

    completeness: ScoreDimension

    logic: ScoreDimension

    expression: ScoreDimension

    strengths: List[str]

    weaknesses: List[str]

    missing_knowledge: List[str]

    suggestion: str

    reference_response: str
