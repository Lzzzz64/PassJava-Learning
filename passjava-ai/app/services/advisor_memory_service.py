import logging
from uuid import UUID
from uuid import uuid4
from langchain_core.messages import (
    BaseMessage,
    HumanMessage,
    AIMessage
)

from langgraph.checkpoint.redis.aio import (
    AsyncRedisSaver
)

from redis.exceptions import RedisError

from app.schemas.advisor import (
    AdvisorRequest,
    AdvisorHistoryMessage
)


logger = logging.getLogger(__name__)


class HistoryRequiredError(Exception):
    """Checkpoint不存在，需要Java提供历史记录。"""


class MemoryUnavailableError(Exception):
    """Redis会话记忆服务不可用。"""


# ==========================================
# 1. 创建会话配置
# ==========================================

def build_advisor_config(
        user_id: int,
        conversation_id: UUID
) -> dict:

    thread_id = (
        f"user:{user_id}:"
        f"conversation:{conversation_id}"
    )

    return {
        "configurable": {
            "thread_id": thread_id
        }
    }


# ==========================================
# 2. 检查Checkpoint是否存在
# ==========================================

async def checkpoint_exists(
        checkpointer: AsyncRedisSaver,
        config: dict
) -> bool:

    try:

        checkpoint = await checkpointer.aget_tuple(
            config
        )

        return checkpoint is not None

    except (RedisError, TimeoutError) as exc:

        logger.exception(
            "Redis Checkpoint读取失败"
        )

        raise MemoryUnavailableError(
            "AI会话记忆服务暂不可用"
        ) from exc


# ==========================================
# 3. 将MySQL历史记录转换为LangChain消息
# ==========================================

def restore_history_messages(
        history_messages: list[AdvisorHistoryMessage]
) -> list[BaseMessage]:

    messages: list[BaseMessage] = []

    for message in history_messages:

        if message.role == "USER":

            messages.append(
                HumanMessage(
                    content=message.content
                )
            )

        elif message.role == "ASSISTANT":

            messages.append(
                AIMessage(
                    content=message.content
                )
            )

    return messages


# ==========================================
# 4. 构建本次Agent的输入消息
# ==========================================

async def prepare_advisor_messages(
        request: AdvisorRequest,
        checkpointer: AsyncRedisSaver,
        config: dict,
        message_id
) -> list[BaseMessage]:
    logger.info(
        "收到Advisor请求，conversation_id=%s，history_size=%s",
        request.conversation_id,
        len(request.history_messages)
        if request.history_messages is not None
        else None)

    exists = await checkpoint_exists(
        checkpointer=checkpointer,
        config=config
    )

    # 当前用户的新消息

    current_message = HumanMessage(
        content=request.message,
        id=message_id
    )

    # 情况1：Redis中存在Checkpoint
    if exists:

        logger.info(
            "Advisor Checkpoint命中"
        )

        return [current_message]

    # 情况2：Checkpoint不存在，Java未提供历史
    if request.history_messages is None:

        logger.info(
            "Advisor Checkpoint未命中，需要恢复历史消息"
        )

        raise HistoryRequiredError()

    # 情况3：Java已经提供历史消息
    messages = restore_history_messages(
        request.history_messages
    )

    logger.info(
        "Advisor历史消息恢复，history_count=%s",
        len(messages)
    )

    # 历史消息最后追加当前消息
    messages.append(current_message)

    return messages

