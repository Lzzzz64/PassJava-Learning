import asyncio

import pytest

from fastapi import HTTPException

from app.core.concurrency import (
    AiConcurrencyGuard
)


# ==========================================
# 1. 创建测试并发控制器
# ==========================================

def create_guard(

        global_limit=3,

        advisor_limit=2,

        score_limit=2,

        max_waiting=10,

        endpoint_max_waiting=10,

        wait_timeout=1.0
):

    return AiConcurrencyGuard(

        global_limit=global_limit,

        endpoint_limits={
            "advisor": advisor_limit,
            "score": score_limit
        },

        max_waiting=max_waiting,

        endpoint_max_waiting=endpoint_max_waiting,

        wait_timeout=wait_timeout
    )


# ==========================================
# 2. 测试单接口并发限制
# ==========================================

@pytest.mark.asyncio
async def test_endpoint_concurrency():

    guard = create_guard()

    active = 0

    max_active = 0

    async def task():

        nonlocal active, max_active

        async with guard.acquire("advisor"):

            active += 1

            max_active = max(
                max_active,
                active
            )

            try:

                await asyncio.sleep(0.05)

            finally:

                active -= 1

    await asyncio.gather(
        *[task() for _ in range(6)]
    )

    assert max_active == 2

    assert active == 0

    print("最大Advisor并发数量：", max_active)


# ==========================================
# 3. 测试服务级并发限制
# ==========================================

@pytest.mark.asyncio
async def test_global_concurrency():

    guard = create_guard(
        global_limit=3,
        advisor_limit=3,
        score_limit=3
    )

    active = 0

    max_active = 0

    async def task(action: str):

        nonlocal active, max_active

        async with guard.acquire(action):

            active += 1

            max_active = max(
                max_active,
                active
            )

            try:

                await asyncio.sleep(0.05)

            finally:

                active -= 1

    await asyncio.gather(

        *[task("advisor") for _ in range(4)],

        *[task("score") for _ in range(4)]
    )

    assert max_active == 3

    assert active == 0

    print("服务最大并发数量：", max_active)


# ==========================================
# 4. 测试等待超时
# ==========================================

@pytest.mark.asyncio
async def test_wait_timeout():

    guard = create_guard(

        global_limit=1,

        advisor_limit=1,

        score_limit=1,

        wait_timeout=0.05
    )

    # Advisor占用服务级许可

    async with guard.acquire("advisor"):

        # Score不能获得服务级许可

        with pytest.raises(HTTPException) as exc:

            async with guard.acquire("score"):

                pytest.fail("不应该获得许可")

        assert exc.value.status_code == 503

    # 验证等待超时后，Score许可没有泄漏

    async with guard.acquire("score"):

        pass

    assert guard.waiting_count == 0

    print("等待超时及许可释放测试通过")


# ==========================================
# 5. 测试异常后释放信号量
# ==========================================

@pytest.mark.asyncio
async def test_release_after_exception():

    guard = create_guard(
        global_limit=1,
        advisor_limit=1
    )

    with pytest.raises(RuntimeError):

        async with guard.acquire("advisor"):

            raise RuntimeError("模拟LLM调用失败")

    # 上一次异常不影响之后的调用

    async with guard.acquire("advisor"):

        pass

    print("异常后许可释放测试通过")


# ==========================================
# 6. 测试等待队列限制及任务取消
# ==========================================

@pytest.mark.asyncio
async def test_queue_full():

    guard = create_guard(

        global_limit=1,

        advisor_limit=1,

        max_waiting=1,

        endpoint_max_waiting=1
    )

    async def waiting_task():

        async with guard.acquire("advisor"):

            pass

    async with guard.acquire("advisor"):

        pending = asyncio.create_task(
            waiting_task()
        )

        try:

            # 等待第二个任务进入等待阶段

            async with asyncio.timeout(0.5):

                while guard.waiting_count == 0:

                    await asyncio.sleep(0)

            # 第三个任务应被直接拒绝

            with pytest.raises(HTTPException) as exc:

                async with guard.acquire("advisor"):

                    pytest.fail("等待队列已满")

            assert exc.value.status_code == 503

        finally:

            pending.cancel()

            with pytest.raises(asyncio.CancelledError):

                await pending

    assert guard.waiting_count == 0

    async with guard.acquire("advisor"):

        pass

    print("等待队列限制及取消测试通过")