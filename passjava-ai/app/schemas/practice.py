from typing import Literal

from pydantic import BaseModel, Field, ConfigDict


# ==========================================
# 1. 难度类型
# ==========================================

Difficulty = Literal["easy", "medium", "hard"]


# ==========================================
# 2. 专项出题请求
# ==========================================

class PracticeRequest(BaseModel):

    model_config = ConfigDict(
        extra="forbid",
        str_strip_whitespace=True
    )

    knowledge: str = Field(
        ...,
        min_length=1,
        max_length=200,
        description="需要练习的目标知识点"
    )

    difficulty: Difficulty = Field(
        default="medium",
        description="题目难度"
    )

    count: int = Field(
        default=3,
        ge=1,
        le=3,
        description="生成题目数量"
    )


# ==========================================
# 3. 单道 AI 生成题目
# ==========================================

class GeneratedQuestion(BaseModel):

    model_config = ConfigDict(extra="forbid")

    title: str = Field(
        ...,
        description="完整的面试题目"
    )

    reference_answer: str = Field(
        ...,
        description="准确、完整的参考答案"
    )

    explanation: str = Field(
        ...,
        description="题目考察目的和详细解析"
    )

    knowledge_points: list[str] = Field(
        ...,
        description="题目涉及的知识点"
    )

    source_ids: list[int] = Field(
        ...,
        description="生成题目所使用的检索片段编号"
    )


# ==========================================
# 4. LLM 结构化输出
# ==========================================

class PracticeGeneration(BaseModel):

    model_config = ConfigDict(extra="forbid")

    questions: list[GeneratedQuestion]


# ==========================================
# 5. RAG 知识来源
# ==========================================

class KnowledgeSource(BaseModel):

    source_id: int

    source: str

    category: str

    chunk_index: int

    score: float


# ==========================================
# 6. 最终出题响应
# ==========================================

class PracticeResponse(BaseModel):

    knowledge: str

    difficulty: Difficulty

    total: int

    questions: list[GeneratedQuestion]

    sources: list[KnowledgeSource]

class PracticeItem(BaseModel):

    # 知识点名称
    knowledge: str = Field(
        ...,
        min_length=1,
        max_length=200,
        description="需要练习的知识点，不允许重复"
    )

    # 当前知识点需要生成的题目数量
    count: int = Field(
        ...,
        ge=1,
        strict=True,
        description="该知识点需要生成的题目数量"
    )