import secrets

from uuid import UUID

from fastapi import (
    APIRouter,
    Header,
    HTTPException,
    Request,
    Response
)

from app.core.config import settings

from app.services.conversation_memory_service import (
    delete_conversation_memory
)


router = APIRouter(
    prefix="/api/v1/conversation",
    tags=["删除会话 checkpoint redis缓存"]
)


@router.delete(
    "/{user_id}/{conversation_id}",
    status_code=204
)
async def delete_memory(
        user_id: int,
        conversation_id: UUID,
        request: Request,
):

    # 2. 获取已经初始化的Checkpointer
    checkpointer = request.app.state.checkpointer

    # 3. 删除会话状态
    await delete_conversation_memory(
        user_id=user_id,
        conversation_id=str(conversation_id),
        checkpointer=checkpointer
    )

    # 4. 返回成功
    return Response(status_code=204)