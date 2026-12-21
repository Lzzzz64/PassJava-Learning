from pydantic_settings import BaseSettings, SettingsConfigDict
from pydantic import SecretStr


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

    # Pydantic 配置
    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=True,
        extra="ignore"
    )


# 创建全局配置对象
settings = Settings()