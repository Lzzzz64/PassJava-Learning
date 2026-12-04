from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.core.config import settings
from app.core.llm import create_llm
from app.api.routes.chat import router as chat_router
from app.api.routes.score import router as score_router

@asynccontextmanager
async def lifespan(app: FastAPI):

    # =========================
    # 服务启动
    # =========================

    print("正在初始化大模型...")

    app.state.llm = create_llm()

    print("大模型客户端初始化成功！")

    yield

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


# 注册路由
app.include_router(chat_router)
app.include_router(score_router)

@app.get("/api/v1/health")
async def health():

    return {
        "status": "UP",
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION
    }

# python -m uvicorn app.main:app --reload