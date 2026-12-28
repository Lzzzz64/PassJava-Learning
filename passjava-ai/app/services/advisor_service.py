
from uuid import uuid4

from langchain_core.messages import (
    HumanMessage,
    AIMessage,
    ToolMessage
)

from app.agents.context import AdvisorContext

from app.schemas.advisor import (
    AdvisorRequest,
    AdvisorResponse
)

from app.schemas.practice import PracticeResponse
from langgraph.checkpoint.redis.aio import (
    AsyncRedisSaver
)

from app.services.advisor_memory_service import (
    build_advisor_config,
    prepare_advisor_messages
)

def extract_text(message: AIMessage) -> str:

    content = message.content

    # 普通文本响应
    if isinstance(content, str):

        return content

    # 兼容消息内容为列表的情况
    if isinstance(content, list):

        texts = []

        for item in content:

            if isinstance(item, str):

                texts.append(item)

            elif isinstance(item, dict):

                if item.get("type") == "text":

                    texts.append(
                        item.get("text", "")
                    )

        return "\n".join(texts)

    return ""


async def chat_with_advisor(
        request: AdvisorRequest,
        agent,
        checkpointer: AsyncRedisSaver
) -> AdvisorResponse:

    # ==========================================
    # 1. 构建隔离后的会话 ID
    # ==========================================
    config = build_advisor_config(
        user_id=request.user_id, conversation_id=request.conversation_id)

    # ==========================================
    # 2. 构建最新 Runtime Context
    # ==========================================

    context = AdvisorContext(
        user_id=request.user_id,

        overview=request.overview,

        knowledge_analysis=(
            request.knowledge_analysis
        )
    )

    # ==========================================
    # 3. 创建本轮用户消息
    # ==========================================
    message_id = str(uuid4())
    messages = await prepare_advisor_messages(
        request=request, checkpointer=checkpointer, config=config, message_id=message_id)


    # ==========================================
    # 4. 执行 Agent
    # ==========================================

    result = await agent.ainvoke(
        {
            "messages": messages
        },
        config=config,
        context=context
    )
    print(result)

    # ==========================================
    # 5. 获取本轮新增消息
    # ==========================================

    messages = result["messages"]

    start_index = next(
        (
            index
            for index, message in enumerate(messages)
            if message.id == message_id
        ),
        None
    )

    if start_index is None:

        raise RuntimeError(
            "无法识别本轮 Agent 消息"
        )

    current_messages = messages[start_index + 1:]

    # ==========================================
    # 6. 提取工具调用和专项题目
    # ==========================================

    tools_used = []

    generated_practices = []

    for message in current_messages:

        if not isinstance(message, ToolMessage):
            continue

        if getattr(message, "status", "success") == "error":
            continue

        if message.name:

            tools_used.append(message.name)

        if message.name == "generate_practice":

            artifact = message.artifact

            if artifact is not None:
                for item in artifact:
                    practice = PracticeResponse.model_validate(
                        item
                    )
                    generated_practices.append(practice)

    # ==========================================
    # 7. 提取最终 AI 回复
    # ==========================================

    answer = ""

    if current_messages:

        last_message = current_messages[-1]

        if isinstance(last_message, AIMessage):

            if not last_message.tool_calls:

                answer = extract_text(last_message)

    if not answer.strip():

        answer = (
            "本轮处理已结束，"
            "但未生成完整的自然语言回复。"
        )

    # ==========================================
    # 8. 返回本轮执行结果
    # ==========================================

    return AdvisorResponse(
        conversation_id=request.conversation_id,

        answer=answer,

        tools_used=list(dict.fromkeys(tools_used)),

        generated_practices=generated_practices
    )
