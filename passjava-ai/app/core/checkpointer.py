import logging

from contextlib import asynccontextmanager

from langgraph.checkpoint.redis.aio import AsyncRedisSaver

from app.core.config import settings


logger = logging.getLogger(__name__)


@asynccontextmanager
async def create_redis_checkpointer():

    async with AsyncRedisSaver.from_conn_string(
            settings.AI_MEMORY_REDIS_URL,
            ttl={
                "default_ttl": 1 * 24 * 60,
                "refresh_on_read": True
            }
    ) as checkpointer:

        await checkpointer.asetup()

        logger.info("Redis Checkpointer 初始化成功")

        yield checkpointer

    logger.info("Redis Checkpointer 连接已关闭")