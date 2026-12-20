
from fastapi.concurrency import run_in_threadpool

from app.prompts.practice import practice_prompt

from app.rag.retriever import retrieve_knowledge

from app.schemas.practice import (
    PracticeRequest,
    PracticeResponse,
    PracticeGeneration,
    KnowledgeSource
)

import logging

from time import perf_counter

logger = logging.getLogger("uvicorn.error")
# ==========================================
# 1. 自定义业务异常
# ==========================================

class KnowledgeNotFoundError(RuntimeError):
    pass


class PracticeValidationError(RuntimeError):
    pass


# ==========================================
# 2. 构建 RAG 上下文
# ==========================================

def build_context(results):

    context_list = []

    for index, item in enumerate(results, start=1):

        context_list.append(
            f"""
【知识片段 {index}】

来源：{item["source"]}

分类：{item["category"]}

内容：
{item["content"]}
"""
        )

    return "\n\n".join(context_list)


# ==========================================
# 3. 校验生成结果
# ==========================================

def validate_generation(
        generation: PracticeGeneration,
        expected_count: int,
        source_count: int
):

    # 检查题目数量
    if len(generation.questions) != expected_count:

        raise PracticeValidationError(
            "生成题目数量与请求数量不一致"
        )

    # 用于检查重复题目
    titles = set()

    for question in generation.questions:

        title = question.title.strip()

        reference_answer = question.reference_answer.strip()

        explanation = question.explanation.strip()

        # 检查题目
        if not title or len(title) > 2000:

            raise PracticeValidationError(
                "题目内容为空或长度超出限制"
            )

        # 检查参考答案
        if not reference_answer or len(reference_answer) > 5000:

            raise PracticeValidationError(
                "参考答案为空或长度超出限制"
            )

        # 检查解析
        if not explanation:

            raise PracticeValidationError(
                "生成题目缺少解析"
            )

        # 检查知识点
        if not question.knowledge_points or not all(
                point.strip()
                for point in question.knowledge_points
        ):

            raise PracticeValidationError(
                "生成题目缺少有效知识点"
            )

        # 检查是否存在重复题目
        normalized_title = "".join(title.split()).casefold()

        if normalized_title in titles:

            raise PracticeValidationError(
                "生成结果中存在重复题目"
            )

        titles.add(normalized_title)

        # 检查知识来源
        if not question.source_ids:

            raise PracticeValidationError(
                "生成题目缺少知识来源"
            )

        for source_id in question.source_ids:

            if not 1 <= source_id <= source_count:

                raise PracticeValidationError(
                    f"无效的知识来源编号：{source_id}"
                )


# ==========================================
# 4. RAG 个性化出题
# ==========================================

async def generate_practice(
        request: PracticeRequest,
        llm
) -> PracticeResponse:

    # --------------------------------------
    # 4.1 根据目标知识点检索知识库
    # --------------------------------------
    start_time = perf_counter()
    results = await run_in_threadpool(
        retrieve_knowledge,
        query=request.knowledge,
        k=3 + request.count
    )
    logger.info(
        "stage=rag_retrieval duration=%.3fs",
        perf_counter() - start_time
    )

    # 检查检索结果
    if not results:

        raise KnowledgeNotFoundError(
            f"没有找到相关知识：{request.knowledge}"
        )

    # --------------------------------------
    # 4.2 构建知识上下文
    # --------------------------------------

    context = build_context(results)

    # --------------------------------------
    # 4.3 定义结构化输出
    # --------------------------------------

    structured_llm = llm.with_structured_output(
        PracticeGeneration,
        method="function_calling"
    )

    # --------------------------------------
    # 4.4 创建出题 Chain
    # --------------------------------------

    practice_chain = practice_prompt | structured_llm

    # --------------------------------------
    # 4.5 调用大模型
    # --------------------------------------
    start_time = perf_counter()
    generation: PracticeGeneration = (
        await practice_chain.ainvoke(
            {
                "knowledge": request.knowledge,

                "difficulty": request.difficulty,

                "count": request.count,

                "context": context
            }
        )
    )
    logger.info(
        "stage=question_generation duration=%.3fs",
        perf_counter() - start_time
    )
    # --------------------------------------
    # 4.6 校验生成结果
    # --------------------------------------

    validate_generation(
        generation=generation,
        expected_count=request.count,
        source_count=len(results)
    )

    # --------------------------------------
    # 4.7 构建知识来源列表
    # --------------------------------------

    sources = [
        KnowledgeSource(
            source_id=index,
            source=item["source"],
            category=item["category"],
            chunk_index=item["chunk_index"],
            score=item["score"]
        )
        for index, item in enumerate(results, start=1)
    ]

    # --------------------------------------
    # 4.8 返回最终结果
    # --------------------------------------

    return PracticeResponse(
        knowledge=request.knowledge,

        difficulty=request.difficulty,

        total=len(generation.questions),

        questions=generation.questions,

        sources=sources
    )
