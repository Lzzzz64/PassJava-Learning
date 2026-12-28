# 管理对话中checkpoint缓存

async def delete_conversation_memory(
        user_id: int,
        conversation_id: str,
        checkpointer
) -> None:

    thread_id = (
        f"user:{user_id}:"
        f"conversation:{conversation_id}"
    )

    await checkpointer.adelete_thread(
        thread_id
    )