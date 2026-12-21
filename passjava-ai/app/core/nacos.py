import logging
import socket

from v2.nacos import (
    ClientConfigBuilder,
    NacosNamingService,
    RegisterInstanceParam,
    DeregisterInstanceParam
)

from app.core.config import settings


logger = logging.getLogger(__name__)


class NacosServiceRegistry:

    def __init__(self):

        self.client = None

        self.instance_ip = None

        self.registered = False

    # ==========================================
    # 1. 获取服务实例 IP
    # ==========================================

    def get_instance_ip(self) -> str:

        if settings.NACOS_INSTANCE_IP:

            return settings.NACOS_INSTANCE_IP

        return socket.gethostbyname(
            socket.gethostname()
        )

    # ==========================================
    # 2. 注册服务
    # ==========================================

    async def register(self):

        if not settings.NACOS_ENABLED:

            logger.info("Nacos 服务注册未启用")

            return

        self.instance_ip = self.get_instance_ip()

        builder = (
            ClientConfigBuilder()
            .server_address(settings.NACOS_SERVER_ADDR)
            .namespace_id(settings.NACOS_NAMESPACE)
        )

        if settings.NACOS_USERNAME:

            builder.username(settings.NACOS_USERNAME)

            builder.password(
                settings.NACOS_PASSWORD.get_secret_value()
            )

        client_config = builder.build()

        try:

            # 创建 Nacos Naming 客户端
            self.client = (
                await NacosNamingService.create_naming_service(
                    client_config
                )
            )

            # 构造注册信息
            request = RegisterInstanceParam(

                service_name=settings.NACOS_SERVICE_NAME,

                group_name=settings.NACOS_GROUP,

                cluster_name=settings.NACOS_CLUSTER,

                ip=self.instance_ip,

                port=settings.NACOS_INSTANCE_PORT,

                weight=1.0,

                enabled=True,

                healthy=True,

                ephemeral=True,

                metadata={
                    "language": "python",
                    "framework": "fastapi"
                }
            )

            # 注册当前服务实例
            result = await self.client.register_instance(
                request
            )

            if not result:

                raise RuntimeError("AI 服务注册失败")

            self.registered = True

            logger.info(
                "AI 服务注册成功：%s -> %s:%s",
                settings.NACOS_SERVICE_NAME,
                self.instance_ip,
                settings.NACOS_INSTANCE_PORT
            )

        except Exception:

            logger.exception("Nacos 服务注册失败")

            if self.client is not None:

                await self.shutdown()

            raise

    # ==========================================
    # 3. 注销服务
    # ==========================================

    async def deregister(self):

        if not self.registered or self.client is None:

            return

        request = DeregisterInstanceParam(

            service_name=settings.NACOS_SERVICE_NAME,

            group_name=settings.NACOS_GROUP,

            cluster_name=settings.NACOS_CLUSTER,

            ip=self.instance_ip,

            port=settings.NACOS_INSTANCE_PORT,

            ephemeral=True
        )

        result = await self.client.deregister_instance(
            request
        )

        if not result:

            raise RuntimeError("AI 服务注销失败")

        self.registered = False

        logger.info(
            "AI 服务注销成功：%s",
            settings.NACOS_SERVICE_NAME
        )

    # ==========================================
    # 4. 关闭 Nacos 客户端
    # ==========================================

    async def shutdown(self):

        if self.client is None:

            return

        try:

            await self.client.shutdown()

        finally:

            self.client = None

            self.registered = False


nacos_registry = NacosServiceRegistry()