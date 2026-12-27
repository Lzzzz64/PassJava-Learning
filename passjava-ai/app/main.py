
from fastapi import FastAPI

from app.core.checkpointer import create_redis_checkpointer
from app.core.concurrency import AiConcurrencyGuard
from app.core.config import settings
from app.core.llm import create_llm
from app.agents.advisor import create_advisor_agent
from app.api.routes.chat import router as chat_router
from app.api.routes.score import router as score_router
from app.api.routes.profile import router as profile_router
from app.api.routes.rag import router as rag_router
from app.api.routes.practice import (router as practice_router)
from app.api.routes.advisor import router as advisor_router
from app.api.routes.conversation import router as conversation_router
from app.workflows.score_graph import create_score_graph
import logging
from app.middleware.request_logging import (
    request_logging_middleware
)
from prometheus_client import make_asgi_app
from app.core.nacos import nacos_registry
from contextlib import asynccontextmanager, AsyncExitStack


logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s - %(name)s - %(levelname)s - %(message)s"
)

@asynccontextmanager
async def lifespan(app: FastAPI):

    async with AsyncExitStack() as stack:

        # =========================
        # 1. 初始化大模型
        # =========================

        print("正在初始化大模型...")

        app.state.llm = create_llm()

        print("大模型客户端初始化成功！")

        # =========================
        # 2. 创建评分工作流
        # =========================

        print("正在创建评分工作流...")

        app.state.score_graph = create_score_graph(
            app.state.llm
        )

        print("评分工作流创建成功！")

        # =========================
        # 3. 初始化 Redis Checkpointer
        # =========================

        print("正在初始化 Redis Checkpointer...")

        app.state.checkpointer = await stack.enter_async_context(
            create_redis_checkpointer()
        )

        print("Redis Checkpointer 初始化成功！")

        # =========================
        # 4. 创建学习顾问智能体
        # =========================

        print("正在创建学习顾问智能体...")

        app.state.agent = create_advisor_agent(
            app.state.llm,
            checkpointer=app.state.checkpointer
        )

        print("学习顾问智能体创建成功！")

        # =========================
        # 5. 初始化并发控制器
        # =========================

        app.state.ai_concurrency_guard = AiConcurrencyGuard(
            global_limit=settings.AI_MAX_CONCURRENT_REQUESTS,
            endpoint_limits={
                "score": settings.AI_SCORE_MAX_CONCURRENT,
                "profile": settings.AI_PROFILE_MAX_CONCURRENT,
                "practice": settings.AI_PRACTICE_MAX_CONCURRENT,
                "advisor": settings.AI_ADVISOR_MAX_CONCURRENT
            },
            max_waiting=settings.AI_MAX_WAITING_REQUESTS,
            endpoint_max_waiting=settings.AI_ENDPOINT_MAX_WAITING,
            wait_timeout=settings.AI_QUEUE_TIMEOUT_SECONDS
        )

        try:

            # =========================
            # 6. 注册 Nacos 服务
            # =========================

            await nacos_registry.register()

            # =========================
            # 7. AI 服务运行
            # =========================

            yield

        finally:

            # =========================
            # 8. 注销 Nacos 服务
            # =========================

            try:
                await nacos_registry.deregister()

            finally:

                # 关闭 Nacos 客户端
                await nacos_registry.shutdown()

    # 退出 AsyncExitStack
    # 自动释放 Redis Checkpointer 连接资源

    print("PassJava AI Service 正在关闭...")

app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    debug=settings.DEBUG,
    lifespan=lifespan
)
app.middleware("http")(
    request_logging_middleware
)

metrics_app = make_asgi_app()
app.mount("/metrics", metrics_app)
# 注册路由
app.include_router(chat_router)
app.include_router(score_router)
app.include_router(profile_router)
app.include_router(rag_router)
app.include_router(practice_router)
app.include_router(advisor_router)
app.include_router(conversation_router)

@app.get("/api/v1/health")
async def health():

    return {
        "status": "UP",
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION
    }

# python -m uvicorn app.main:app --reload