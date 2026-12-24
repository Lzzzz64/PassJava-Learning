from pydantic_settings import BaseSettings, SettingsConfigDict
from pydantic import SecretStr, Field


class Settings(BaseSettings):

    # 应用配置
    APP_NAME: str = "PassJava AI Service"
    APP_VERSION: str = "1.0.0"
    APP_HOST: str = "0.0.0.0"
    APP_PORT: int = 8000
    DEBUG: bool = True

    # 大模型配置
    LLM_MODEL: str
    LLM_API_KEY: SecretStr
    LLM_BASE_URL: str
    LLM_TEMPERATURE: float = 0

    # Nacos 注册配置
    NACOS_ENABLED: bool = False
    NACOS_SERVER_ADDR: str = "localhost:8848"
    NACOS_SERVICE_NAME: str = "passjava-ai-service"
    NACOS_NAMESPACE: str = "public"
    NACOS_GROUP: str = "DEFAULT_GROUP"
    NACOS_CLUSTER: str = "DEFAULT"
    NACOS_INSTANCE_IP: str = ""
    NACOS_INSTANCE_PORT: int = 8000
    NACOS_USERNAME: str = "nacos"
    NACOS_PASSWORD: SecretStr = SecretStr("")

    # ==========================================
    # AI服务并发控制配置
    # ==========================================
    AI_MAX_CONCURRENT_REQUESTS: int = Field(default=8, ge=1)
    AI_SCORE_MAX_CONCURRENT: int = Field(default=4, ge=1)
    AI_PROFILE_MAX_CONCURRENT: int = Field(default=2, ge=1)
    AI_PRACTICE_MAX_CONCURRENT: int = Field(default=2, ge=1)
    AI_ADVISOR_MAX_CONCURRENT: int = Field(default=3, ge=1)
    AI_MAX_WAITING_REQUESTS: int = Field(default=16, ge=1)
    AI_ENDPOINT_MAX_WAITING: int = Field(default=4, ge=1)
    AI_QUEUE_TIMEOUT_SECONDS: float = Field(default=2.0, gt=0)

    # checkpoint缓存redis地址
    AI_MEMORY_REDIS_URL: str = "redis://localhost:6380"

    # Pydantic 配置
    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=True,
        extra="ignore"
    )


# 创建全局配置对象
settings = Settings()