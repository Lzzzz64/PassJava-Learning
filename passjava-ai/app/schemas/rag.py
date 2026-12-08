from pydantic import BaseModel, Field

from typing import List

class RagSearchRequest(BaseModel):
    query: str = Field(
        ...,
        min_length=1,
        max_length=1000,
        description="需要检索的知识点")

    k: int = Field(
        default=3,
        ge=1,
        le=10,
        description="返回检索的数量"
    )

class RagSearchResult(BaseModel):
    content: str
    source: str
    category: str
    chunk_index: int
    score: float

class RagSearchResponse(BaseModel):
    query: str
    total: int
    results: List[RagSearchResult]
