import time
import logging

from fastapi import APIRouter, Request, HTTPException

from app.schemas.rag import (
    RagSearchRequest,
    RagSearchResponse,
    RagSearchResult
)

from app.rag.retriever import retrieve_knowledge

logger = logging.getLogger(__name__)


router = APIRouter(
    prefix="/api/v1/rag",
    tags=["RAG 知识检索"]
)


@router.post("", response_model=RagSearchResponse)
async def search_knowledge(
        request: RagSearchRequest,
        http_request: Request
):
    start = time.perf_counter()

    logger.info("开始RAG知识检索")

    try:

        results = retrieve_knowledge(request.query, request.k)

        response_results = [RagSearchResult(**item)
                            for item in results]

        elapsed = time.perf_counter() - start

        logger.info(
            "RAG知识检索完成，耗时 %.2f 秒",
            elapsed
        )

        return RagSearchResponse(
                query=request.query,
                total=len(response_results),
                results=response_results
            )

    except Exception as e:
        logger.exception("RAG 知识检索失败")

        raise HTTPException(
            status_code=500,
            detail="知识检索失败，请检查 Milvus 和 Embedding 服务"
        ) from e


