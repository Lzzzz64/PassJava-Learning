import logging

from time import perf_counter
from uuid import uuid4

from fastapi import Request
from app.core.metrics import (
    AI_REQUEST_COUNT,
    AI_REQUEST_DURATION
)

logger = logging.getLogger("uvicorn.error")


async def request_logging_middleware(
        request: Request,
        call_next
):

    # 忽略健康检查和监控请求
    if request.url.path in {
        "/api/v1/health",
        "/metrics",
        "/metrics/"
    }:
        return await call_next(request)

    # 为本次请求生成唯一标识
    request_id = str(uuid4())

    request.state.request_id = request_id

    # 获取请求开始时间
    start_time = perf_counter()

    status_code = 500

    try:

        # 执行真正的业务接口
        response = await call_next(request)

        status_code = response.status_code

        response.headers["X-Request-ID"] = request_id

        return response

    finally:

        # 无论请求成功还是失败，都记录耗时
        duration = perf_counter() - start_time

        route = request.scope.get("route")

        endpoint = getattr(
            route,
            "path",
            "unmatched"
        )

        AI_REQUEST_COUNT.labels(
            endpoint=endpoint,
            status=str(status_code)
        ).inc()

        AI_REQUEST_DURATION.labels(
            endpoint=endpoint
        ).observe(duration)

        logger.info(
            "request_id=%s method=%s path=%s "
            "status=%s duration=%.3fs",
            request_id,
            request.method,
            request.url.path,
            status_code,
            duration
        )