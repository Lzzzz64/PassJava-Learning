
from typing import List
from pydantic import BaseModel, Field, ConfigDict


# ==========================================
# 1. 用户答题概况
# ==========================================

class AnswerOverview(BaseModel):

    model_config = ConfigDict(extra="forbid")

    totalAnswers: int = Field(
        ...,
        ge=0,
        description="总答题数量"
    )

    averageScore: float = Field(
        ...,
        ge=0,
        le=100,
        description="平均得分"
    )

    highestScore: int = Field(
        ...,
        ge=0,
        le=100,
        description="最高得分"
    )

    lowestScore: int = Field(
        ...,
        ge=0,
        le=100,
        description="最低得分"
    )

    correctnessRate: float = Field(
        ...,
        ge=0,
        le=100,
        description="核心知识正确率"
    )

    completenessRate: float = Field(
        ...,
        ge=0,
        le=100,
        description="知识点完整性"
    )

    logicRate: float = Field(
        ...,
        ge=0,
        le=100,
        description="逻辑理解能力"
    )

    expressionRate: float = Field(
        ...,
        ge=0,
        le=100,
        description="表达能力"
    )


# ==========================================
# 2. 单个知识点统计
# ==========================================

class KnowledgePoint(BaseModel):

    model_config = ConfigDict(extra="forbid")

    knowledge: str

    occurrenceCount: int = Field(
        ...,
        ge=0
    )

    questionCount: int = Field(
        ...,
        ge=0
    )

    lastOccurrenceTime: str | None = None


# ==========================================
# 3. 知识点统计集合
# ==========================================

class KnowledgeAnalysis(BaseModel):

    model_config = ConfigDict(extra="forbid")

    totalKnowledgePoints: int = Field(
        ...,
        ge=0
    )

    knowledgePoints: List[KnowledgePoint]


# ==========================================
# 4. 用户画像分析请求
# ==========================================

class ProfileRequest(BaseModel):

    model_config = ConfigDict(extra="forbid")

    overview: AnswerOverview

    knowledge_analysis: KnowledgeAnalysis


# ==========================================
# 5. 优势分析
# ==========================================

class ProfileStrength(BaseModel):

    name: str = Field(
        ...,
        description="优势名称"
    )

    description: str = Field(
        ...,
        description="优势说明"
    )


# ==========================================
# 6. 薄弱点分析
# ==========================================

class ProfileWeakness(BaseModel):

    knowledge: str = Field(
        ...,
        description="薄弱知识点或能力维度"
    )

    reason: str = Field(
        ...,
        description="薄弱原因分析"
    )

    priority: str = Field(
        ...,
        description="优先级：high、medium、low"
    )


# ==========================================
# 7. 学习建议
# ==========================================

class LearningSuggestion(BaseModel):

    knowledge: str = Field(
        ...,
        description="建议学习的知识点"
    )

    reason: str = Field(
        ...,
        description="推荐学习原因"
    )

    action: str = Field(
        ...,
        description="具体学习行动"
    )


# ==========================================
# 8. 最终 AI 用户画像
# ==========================================

class UserProfile(BaseModel):

    model_config = ConfigDict(extra="forbid")

    overall_level: str = Field(
        ...,
        description="整体水平：beginner、intermediate、advanced"
    )

    overall_analysis: str = Field(
        ...,
        description="用户整体技术水平分析"
    )

    strengths: List[ProfileStrength] = Field(
        ...,
        description="用户优势"
    )

    weaknesses: List[ProfileWeakness] = Field(
        ...,
        description="用户薄弱点"
    )

    learning_suggestions: List[LearningSuggestion] = Field(
        ...,
        description="个性化学习建议"
    )

    summary: str = Field(
        ...,
        description="用户知识画像总结"
    )


# ==========================================
# 9. 最终响应
# ==========================================

class ProfileResponse(BaseModel):

    profile: UserProfile

    total_answers: int

    average_score: float
