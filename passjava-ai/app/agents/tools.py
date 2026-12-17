
import json

from langchain.tools import tool, ToolRuntime

from fastapi.concurrency import run_in_threadpool

from app.agents.context import AdvisorContext

from app.schemas.profile import ProfileRequest

from app.schemas.practice import (
    PracticeRequest,
    Difficulty, PracticeItem
)

from app.services.profile_service import (
    analyze_user_profile as profile_service
)

from app.services.practice_service import (
    generate_practice as practice_service
)

from app.rag.retriever import retrieve_knowledge


def create_advisor_tools(llm):

    # ==========================================
    # 1. 用户答题概况工具
    # ==========================================

    @tool
    def get_answer_overview(
            runtime: ToolRuntime[AdvisorContext]
    ) -> dict:
        """
        获取当前登录用户的最新历史答题概况，
        包括答题次数、平均分、最高分、最低分，
        以及正确性、完整性、逻辑和表达得分率。

        当用户询问自己的答题成绩、学习表现、
        平均分或整体答题情况时，使用此工具。
        """

        return runtime.context.overview.model_dump()


    # ==========================================
    # 2. 薄弱知识点统计工具
    # ==========================================

    @tool
    def get_knowledge_analysis(
            runtime: ToolRuntime[AdvisorContext]
    ) -> dict:
        """
        获取当前用户的薄弱知识点统计。

        包括知识点名称、出现次数、涉及题目数量、
        最近一次出现时间。

        当用户想了解自己的薄弱点、
        高频遗漏知识点或复习重点时，使用此工具。
        """

        return (
            runtime.context
            .knowledge_analysis
            .model_dump(mode="json")
        )


    # ==========================================
    # 3. AI 用户画像工具
    # ==========================================

    @tool
    async def analyze_user_profile(
            runtime: ToolRuntime[AdvisorContext]
    ) -> dict:
        """
        根据当前用户的历史答题统计，
        深度分析用户整体技术水平、优势、
        薄弱知识点及个性化学习建议。

        当用户要求综合能力评估、
        用户画像或详细学习规划时使用。

        仅查询平均分或薄弱知识点时，
        不需要调用此工具。
        """

        if runtime.context.overview.totalAnswers == 0:

            return {
                "status": "insufficient_data",
                "message": "当前用户暂无历史答题记录"
            }

        request = ProfileRequest(
            overview=runtime.context.overview,

            knowledge_analysis=(
                runtime.context.knowledge_analysis
            )
        )

        result = await profile_service(
            request=request,
            llm=llm
        )

        return result.model_dump(mode="json")


    # ==========================================
    # 4. RAG 知识检索工具
    # ==========================================

    @tool
    async def search_knowledge(
            query: str,
            top_k: int = 3
    ) -> dict:
        """
        使用 BGE-M3 和 Milvus 混合检索，
        查询 Java 后端技术知识库。

        适用于技术概念解释、技术原理分析、
        面试知识查询等场景。

        query 为需要查询的技术问题。
        top_k 为返回知识片段数量，范围1到5。
        """
        query = query.strip()

        if not query or len(query) > 500:

            return {
                "status": "error",
                "message": "检索内容为空或长度超过限制"
            }

        if not 1 <= top_k <= 5:

            return {
                "status": "error",
                "message": "top_k 必须在1到5之间"
            }

        results = await run_in_threadpool(
            retrieve_knowledge,
            query=query,
            k=top_k
        )

        return {
            "query": query,
            "total": len(results),
            "results": results
        }


    # ==========================================
    # 5. RAG 专项出题工具
    # ==========================================
    @tool(response_format="content_and_artifact")
    async def generate_practice(
            items: list[PracticeItem],
            difficulty: Difficulty = "medium"
    ) -> tuple[str, list[dict]]:
        """
        根据多个薄弱知识点生成个性化 Java 面试练习题。

        此工具内部已经包含 RAG 混合检索，
        因此生成练习题之前不必额外调用知识检索工具。

        items 为知识点及对应出题数量列表。

        每个元素包含：
        - knowledge：知识点名称。
        - count：该知识点需要生成的题目数量。

        difficulty 为统一出题难度，
        只能是 easy、medium、hard。

        出题限制：
        1. 每次最多选择3个不同知识点。
        2. 每个知识点至少生成1道题。
        3. 每轮最多生成3道题。
        4. 超过限制时自动截取，不需要用户确认。
        5. 重复知识点只保留首次出现的记录。
        6. 多个知识点必须合并为一次工具调用。
        7. 工具成功返回即代表本轮出题任务完成。
        8. 不允许再次调用本工具补充剩余题目。
        9. 不允许自行生成工具结果之外的题目。
        10. 如果实际出题数量与用户要求不一致，
            必须在最终回复中向用户解释调整原因。

        例如：

        用户要求 HashMap 和 Redis 各生成2道题。

        正确参数：

        items = [
            {"knowledge": "HashMap", "count": 2},
            {"knowledge": "Redis", "count": 2}
        ]

        实际调整：

        HashMap：2道
        Redis：1道

        只有用户明确要求生成练习题时才调用。
        """

        # ==========================================
        # 1. 定义业务限制
        # ==========================================

        MAX_KNOWLEDGE = 3
        MAX_QUESTIONS = 3

        # ==========================================
        # 2. 参数校验
        # ==========================================

        if not items:

            return (
                json.dumps(
                    {
                        "status": "error",
                        "message": "知识点不能为空"
                    },
                    ensure_ascii=False
                ),
                []
            )

        # ==========================================
        # 3. 记录用户原始请求并去重
        # ==========================================

        unique_items = []

        seen = set()

        duplicated_knowledges = []

        for item in items:

            knowledge = item.knowledge.strip()

            if not knowledge:
                continue

            # 忽略大小写进行去重
            key = knowledge.casefold()

            if key in seen:

                duplicated_knowledges.append(knowledge)

                continue

            seen.add(key)

            unique_items.append(
                PracticeItem(
                    knowledge=knowledge,
                    count=item.count
                )
            )

        if not unique_items:

            return (
                json.dumps(
                    {
                        "status": "error",
                        "message": "没有有效的知识点"
                    },
                    ensure_ascii=False
                ),
                []
            )

        # 用户实际提出的不同知识点数量
        requested_knowledge_count = len(unique_items)

        # 用户原始要求的总题目数量
        requested_question_count = sum(
            item.count
            for item in unique_items
        )

        # ==========================================
        # 4. 记录限制原因
        # ==========================================

        limit_reasons = []

        if requested_knowledge_count > MAX_KNOWLEDGE:

            limit_reasons.append(
                f"每轮最多支持{MAX_KNOWLEDGE}个知识点"
            )

        if requested_question_count > MAX_QUESTIONS:

            limit_reasons.append(
                f"每轮最多生成{MAX_QUESTIONS}道题目"
            )

        if duplicated_knowledges:

            limit_reasons.append(
                "重复知识点已自动去重"
            )

        # ==========================================
        # 5. 截取知识点
        # ==========================================

        valid_items = unique_items[:MAX_KNOWLEDGE]

        # ==========================================
        # 6. 分配题目数量
        # ==========================================

        remaining = MAX_QUESTIONS

        for index, item in enumerate(valid_items):

            # 为后续知识点预留至少一道题
            reserved = len(valid_items) - index - 1

            # 当前知识点可分配的最大数量
            available = remaining - reserved

            # 当前知识点实际分配数量
            item.count = min(
                item.count,
                available
            )

            remaining -= item.count

        # ==========================================
        # 7. 逐个知识点生成题目
        # ==========================================

        results = []

        for item in valid_items:

            request = PracticeRequest(
                knowledge=item.knowledge,
                difficulty=difficulty,
                count=item.count
            )

            result = await practice_service(
                request=request,
                llm=llm
            )

            # 获取完整生成结果
            practice = result.model_dump(
                mode="json"
            )

            # 防止实际返回数量超过分配数量
            questions = practice.get("questions", [])

            questions = questions[:item.count]

            # 使用实际题目数量
            practice["questions"] = questions

            practice["total"] = len(questions)

            # 只保留真正生成了题目的结果
            if questions:

                results.append(practice)

        # ==========================================
        # 8. 统计实际生成数量
        # ==========================================

        total = sum(
            len(result["questions"])
            for result in results
        )

        if total == 0:

            return (
                json.dumps(
                    {
                        "status": "error",
                        "message": "本次未能成功生成题目"
                    },
                    ensure_ascii=False
                ),
                []
            )

        # ==========================================
        # 9. 判断是否与用户原始要求一致
        # ==========================================

        actual_knowledge_count = len(results)

        # 实际生成数量与原始要求进行比较
        adjusted = (
                actual_knowledge_count != requested_knowledge_count
                or total != requested_question_count
        )

        # ==========================================
        # 10. 组织调整说明
        # ==========================================

        if adjusted:

            adjustment_message = (
                f"你原本要求生成{requested_knowledge_count}个知识点、"
                f"共{requested_question_count}道题目。"
            )

            if limit_reasons:

                adjustment_message += (
                        "由于本次出题限制，"
                        + "、".join(limit_reasons)
                        + "。"
                )

            adjustment_message += (
                f"本次实际生成{actual_knowledge_count}个知识点、"
                f"共{total}道题目。"
            )

            # 记录各知识点实际生成数量
            adjustment_details = [
                {
                    "knowledge": result["knowledge"],
                    "total": result["total"]
                }
                for result in results
            ]

        else:

            adjustment_message = (
                f"本次已按照你的要求成功生成{total}道题目。"
            )

            adjustment_details = []

        # ==========================================
        # 11. 提供给 Agent 的公开信息
        # ==========================================

        public_results = [
            {
                "knowledge": result["knowledge"],
                "difficulty": result["difficulty"],
                "total": result["total"],
                "questions": [
                    {
                        "title": question["title"]
                    }
                    for question in result["questions"]
                ]
            }
            for result in results
        ]

        public_result = {

            "status": "generated",

            "completed": True,

            # 是否调整了用户原始要求
            "adjusted": adjusted,

            # 用户原始要求
            "requested_knowledge_count": requested_knowledge_count,

            "requested_question_count": requested_question_count,

            # 实际生成结果
            "actual_knowledge_count": actual_knowledge_count,

            "total": total,

            # 限制原因
            "limit_reasons": limit_reasons,

            # 调整说明
            "adjustment_message": adjustment_message,

            # 每个知识点的实际生成数量
            "adjustment_details": adjustment_details,

            # 实际生成题目
            "results": public_results,

            # 给 Agent 的执行指令
            "instruction": (
                "本轮出题任务已经完成。"
                "请根据adjusted字段判断是否需要向用户解释数量调整。"
                "如果adjusted为true，必须明确说明用户原始要求、"
                "限制原因和实际生成数量。"
                "如果adjusted为false，正常告知生成结果。"
                "禁止再次调用工具，禁止自行编写或补充题目。"
            )
        }

        # ==========================================
        # 12. 返回公开信息和完整 Artifact
        # ==========================================

        return (

            json.dumps(
                public_result,
                ensure_ascii=False
            ),

            results
        )

    # ==========================================
    # 6. 返回 Agent 工具集合
    # ==========================================

    return [
        get_answer_overview,
        get_knowledge_analysis,
        analyze_user_profile,
        search_knowledge,
        generate_practice
    ]
