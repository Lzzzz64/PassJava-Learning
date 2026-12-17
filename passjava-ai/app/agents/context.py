from dataclasses import dataclass

from app.schemas.profile import (
    AnswerOverview,
    KnowledgeAnalysis
)


@dataclass(frozen=True)
class AdvisorContext:

    user_id: int

    overview: AnswerOverview

    knowledge_analysis: KnowledgeAnalysis