from pydantic import BaseModel, Field


class ChatRequest(BaseModel):

    message: str = Field(
        ...,
        min_length=1,
        max_length=2000,
        description="用户输入的消息"
    )


class ChatResponse(BaseModel):

    answer: str = Field(
        ...,
        description="大模型返回的回答"
    )

    model: str = Field(
        ...,
        description="使用的模型名称"
    )