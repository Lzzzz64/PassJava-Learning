from contextlib import asynccontextmanager

from fastapi import FastAPI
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
from app.workflows.score_graph import create_score_graph
import logging
from app.middleware.request_logging import (
    request_logging_middleware
)
from prometheus_client import make_asgi_app
from app.core.nacos import nacos_registry

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s - %(name)s - %(levelname)s - %(message)s"
)
@asynccontextmanager
async def lifespan(app: FastAPI):

    # =========================
    # 服务启动
    # =========================

    print("正在初始化大模型...")

    app.state.llm = create_llm()

    print("大模型客户端初始化成功！")

    # 创建 LangGraph 评分工作流
    print("正在创建评分工作流...")

    app.state.score_graph = create_score_graph(
        app.state.llm
    )

    print("评分工作流创建成功！")

    print("正在创建学习顾问智能体...")

    app.state.agent = create_advisor_agent(
        app.state.llm
    )

    print("学习顾问智能体创建成功！")

    # 初始化并发控制器
    app.state.ai_concurrency_guard = AiConcurrencyGuard(
        global_limit=(settings.AI_MAX_CONCURRENT_REQUESTS),
        endpoint_limits={
            "score": (settings.AI_SCORE_MAX_CONCURRENT),
            "profile": (settings.AI_PROFILE_MAX_CONCURRENT),
            "practice": (settings.AI_PRACTICE_MAX_CONCURRENT),
            "advisor": (settings.AI_ADVISOR_MAX_CONCURRENT)
        },
        max_waiting=(settings.AI_MAX_WAITING_REQUESTS),
        endpoint_max_waiting=(settings.AI_ENDPOINT_MAX_WAITING),
        wait_timeout=(settings.AI_QUEUE_TIMEOUT_SECONDS)
    )

    try:
        # 2. 向 Nacos 注册服务
        await nacos_registry.register()
        # 3. AI 服务运行
        yield
    finally:
        # 4. AI 服务关闭时注销
        try:
            await nacos_registry.deregister()
        finally:
            # 5. 关闭 Nacos 客户端
            await nacos_registry.shutdown()
    # =========================
    # 服务关闭
    # =========================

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

@app.get("/api/v1/health")
async def health():

    return {
        "status": "UP",
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION
    }

# python -m uvicorn app.main:app --reload