from uuid import uuid4
import pytest

from types import SimpleNamespace
from unittest.mock import AsyncMock

from redis.exceptions import ConnectionError

from langchain_core.messages import (
    HumanMessage,
    AIMessage
)

from app.schemas.advisor import (
    AdvisorHistoryMessage
)

from app.services.advisor_memory_service import (
    prepare_advisor_messages,
    HistoryRequiredError,
    MemoryUnavailableError
)


# ==========================================
# 1. Checkpoint命中
# ==========================================

@pytest.mark.asyncio
async def test_checkpoint_hit():

    checkpointer = AsyncMock()

    checkpointer.aget_tuple.return_value = object()

    request = SimpleNamespace(
        message="当前问题",
        history_messages=[
            AdvisorHistoryMessage(
                role="USER",
                content="旧问题"
            )
        ]
    )

    messages = await prepare_advisor_messages(
        request=request,
        checkpointer=checkpointer,
        config={},
        message_id = str(uuid4())
    )

    assert len(messages) == 1

    assert isinstance(
        messages[0],
        HumanMessage
    )

    assert messages[0].content == "当前问题"


# ==========================================
# 2. Checkpoint未命中，需要Java回源
# ==========================================

@pytest.mark.asyncio
async def test_history_required():

    checkpointer = AsyncMock()

    checkpointer.aget_tuple.return_value = None

    request = SimpleNamespace(
        message="当前问题",
        history_messages=None
    )

    with pytest.raises(HistoryRequiredError):

        await prepare_advisor_messages(
            request=request,
            checkpointer=checkpointer,
            config={},
            message_id = str(uuid4())
        )


# ==========================================
# 3. 新会话，无历史消息
# ==========================================

@pytest.mark.asyncio
async def test_empty_history():

    checkpointer = AsyncMock()

    checkpointer.aget_tuple.return_value = None

    request = SimpleNamespace(
        message="第一条消息",
        history_messages=[]
    )

    messages = await prepare_advisor_messages(
        request=request,
        checkpointer=checkpointer,
        config={},
        message_id = str(uuid4())
    )

    assert len(messages) == 1

    assert messages[0].content == "第一条消息"


# ==========================================
# 4. 历史消息恢复
# ==========================================

@pytest.mark.asyncio
async def test_restore_history():

    checkpointer = AsyncMock()

    checkpointer.aget_tuple.return_value = None

    request = SimpleNamespace(
        message="它什么时候扩容？",

        history_messages=[
            AdvisorHistoryMessage(
                role="USER",
                content="介绍HashMap"
            ),
            AdvisorHistoryMessage(
                role="ASSISTANT",
                content="HashMap基于哈希表实现"
            )
        ]
    )

    messages = await prepare_advisor_messages(
        request=request,
        checkpointer=checkpointer,
        config={},
        message_id = str(uuid4())
    )

    assert len(messages) == 3

    assert isinstance(messages[0], HumanMessage)

    assert isinstance(messages[1], AIMessage)

    assert isinstance(messages[2], HumanMessage)

    assert messages[2].content == "它什么时候扩容？"


# ==========================================
# 5. Redis连接异常
# ==========================================

@pytest.mark.asyncio
async def test_redis_unavailable():

    checkpointer = AsyncMock()

    checkpointer.aget_tuple.side_effect = (
        ConnectionError("Redis unavailable")
    )

    request = SimpleNamespace(
        message="当前问题",
        history_messages=None
    )

    with pytest.raises(MemoryUnavailableError):

        await prepare_advisor_messages(
            request=request,
            checkpointer=checkpointer,
            config={},
            message_id = str(uuid4())
        )