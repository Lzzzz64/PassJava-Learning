import asyncio
import time

from contextlib import asynccontextmanager
from typing import AsyncIterator

from fastapi import HTTPException

from app.core.metrics import (
    AI_ACTIVE_REQUESTS,
    AI_WAITING_REQUESTS,
    AI_CONCURRENCY_REJECTED,
    AI_QUEUE_DURATION
)


class AiConcurrencyGuard:

    def __init__(
            self,
            global_limit: int,
            endpoint_limits: dict[str, int],
            max_waiting: int,
            endpoint_max_waiting: int,
            wait_timeout: float
    ):

        # ==========================================
        # 1. 服务级信号量
        # ==========================================

        self.global_semaphore = (
            asyncio.BoundedSemaphore(global_limit)
        )

        # ==========================================
        # 2. 接口级信号量
        # ==========================================

        self.endpoint_semaphores = {
            action: asyncio.BoundedSemaphore(limit)
            for action, limit in endpoint_limits.items()
        }

        # ==========================================
        # 3. 等待请求限制
        # ==========================================

        self.max_waiting = max_waiting

        self.endpoint_max_waiting = (
            endpoint_max_waiting
        )

        self.wait_timeout = wait_timeout

        self.waiting_count = 0

        self.endpoint_waiting = {
            action: 0
            for action in endpoint_limits
        }

    # ==========================================
    # 4. 获取并发执行许可
    # ==========================================

    @asynccontextmanager
    async def acquire(
            self,
            action: str
    ) -> AsyncIterator[None]:

        endpoint_semaphore = (
            self.endpoint_semaphores[action]
        )

        # 4.1 判断等待队列是否已满

        if (
                self.waiting_count >= self.max_waiting
                or
                self.endpoint_waiting[action]
                >= self.endpoint_max_waiting
        ):

            AI_CONCURRENCY_REJECTED.labels(
                action=action,
                reason="queue_full"
            ).inc()

            raise HTTPException(
                status_code=503,
                detail="AI服务繁忙，请稍后重试",
                headers={"Retry-After": "2"}
            )

        # 4.2 记录请求进入等待阶段

        self.waiting_count += 1

        self.endpoint_waiting[action] += 1

        AI_WAITING_REQUESTS.labels(
            action=action
        ).inc()

        start_time = time.perf_counter()

        endpoint_acquired = False

        global_acquired = False

        active = False

        try:

            try:

                # 4.3 限制获取许可的总等待时间

                async with asyncio.timeout(
                        self.wait_timeout
                ):

                    # 先获取接口级许可
                    await endpoint_semaphore.acquire()

                    endpoint_acquired = True

                    # 再获取服务级许可
                    await self.global_semaphore.acquire()

                    global_acquired = True

            except TimeoutError:

                AI_CONCURRENCY_REJECTED.labels(
                    action=action,
                    reason="queue_timeout"
                ).inc()

                raise HTTPException(
                    status_code=503,
                    detail="等待AI服务超时，请稍后重试",
                    headers={"Retry-After": "2"}
                )

            finally:

                # 4.4 结束等待阶段

                self.waiting_count -= 1

                self.endpoint_waiting[action] -= 1

                AI_WAITING_REQUESTS.labels(
                    action=action
                ).dec()

                AI_QUEUE_DURATION.labels(
                    action=action
                ).observe(
                    time.perf_counter() - start_time
                )

            # 4.5 正式进入AI执行阶段

            AI_ACTIVE_REQUESTS.labels(
                action=action
            ).inc()

            active = True

            yield

        finally:

            # 4.6 减少正在执行的请求数量

            if active:

                AI_ACTIVE_REQUESTS.labels(
                    action=action
                ).dec()

            # 4.7 释放已经获得的许可

            if global_acquired:

                self.global_semaphore.release()

            if endpoint_acquired:

                endpoint_semaphore.release()