from uuid import UUID

from pydantic import BaseModel, Field, ConfigDict

from app.schemas.profile import (
    AnswerOverview,
    KnowledgeAnalysis
)
from typing import Literal
from app.schemas.practice import PracticeResponse

class AdvisorHistoryMessage(BaseModel):

    role: Literal["USER", "ASSISTANT"] = Field(
        description="历史消息角色"
    )

    content: str = Field(
        min_length=1,
        max_length=20000,
        description="历史消息内容"
    )

class AdvisorRequest(BaseModel):

    model_config = ConfigDict(
        extra="forbid",
        str_strip_whitespace=True
    )

    # 由 Java 认证上下文提供
    user_id: int = Field(..., gt=0)

    # 多轮对话标识
    conversation_id: UUID

    # 用户发送的消息
    message: str = Field(
        ...,
        min_length=1,
        max_length=3000
    )

    # Task 5 答题概况
    overview: AnswerOverview

    # Task 5 薄弱知识点统计
    knowledge_analysis: KnowledgeAnalysis

    history_messages: list[AdvisorHistoryMessage] | None = Field(
        default=None,
        max_length=20,
        description="Checkpoint过期时用于恢复的历史消息"
    )


class AdvisorResponse(BaseModel):

    conversation_id: UUID

    # Agent 的最终自然语言回答
    answer: str

    # 本轮实际执行的工具名称
    tools_used: list[str]

    # 本轮生成的专项练习批次
    generated_practices: list[PracticeResponse] = Field(
        default_factory=list
    )