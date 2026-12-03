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

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=True,
        extra="ignore"
    )


# 创建全局配置对象
settings = Settings()