
from pymilvus import (
    AnnSearchRequest,
    RRFRanker
)

from app.rag.vector_store import (
    get_vector_store,
    get_embeddings,
    COLLECTION_NAME,
)


# ==========================================
# 1. 检索参数
# ==========================================

DEFAULT_TOP_K = 3

# 每一路召回的候选文档数量
DEFAULT_CANDIDATE_K = 20

# RRF 平滑参数
RRF_K = 60


# ==========================================
# 2. 构建 Dense 检索请求
# ==========================================

def create_dense_request(
        dense_vector,
        candidate_k
):

    return AnnSearchRequest(

        # 查询向量
        data=[dense_vector],

        # Dense 字段
        anns_field="dense_vector",

        # 检索参数
        param={
            "metric_type": "COSINE",
            "params": {}
        },

        # 候选文档数量
        limit=candidate_k
    )


# ==========================================
# 3. 构建 Sparse 检索请求
# ==========================================

def create_sparse_request(
        sparse_vector,
        candidate_k
):

    return AnnSearchRequest(

        # 查询稀疏向量
        data=[sparse_vector],

        # Sparse 字段
        anns_field="sparse_vector",

        # 检索参数
        param={
            "metric_type": "IP",
            "params": {}
        },

        # 候选文档数量
        limit=candidate_k
    )


# ==========================================
# 4. 执行 Dense + Sparse 混合检索
# ==========================================

def hybrid_search(
        query: str,
        top_k: int = DEFAULT_TOP_K,
        candidate_k: int = DEFAULT_CANDIDATE_K
):

    if not query or not query.strip():
        raise ValueError("查询内容不能为空")

    if top_k <= 0:
        raise ValueError("top_k 必须大于 0")

    if candidate_k <= 0:
        raise ValueError("candidate_k 必须大于 0")

    if candidate_k < top_k:
        raise ValueError(
            "candidate_k 不能小于 top_k"
        )

    # ======================================
    # 4.1 获取 Milvus 客户端
    # ======================================

    client = get_vector_store()

    # ======================================
    # 4.2 获取 BGE-M3 模型
    # ======================================

    embeddings = get_embeddings()

    # ======================================
    # 4.3 生成查询向量
    # ======================================

    vectors = embeddings.encode_hybrid(
        [query]
    )

    dense_vector = (
        vectors["dense_vectors"][0]
    )

    sparse_vector = (
        vectors["sparse_vectors"][0]
    )

    # ======================================
    # 4.4 构建 Dense 检索请求
    # ======================================

    dense_request = create_dense_request(
        dense_vector=dense_vector,
        candidate_k=candidate_k
    )

    # ======================================
    # 4.5 构建 Sparse 检索请求
    # ======================================

    sparse_request = create_sparse_request(
        sparse_vector=sparse_vector,
        candidate_k=candidate_k
    )

    # ======================================
    # 4.6 创建 RRF 排序器
    # ======================================

    ranker = RRFRanker(
        k=RRF_K
    )

    # ======================================
    # 4.7 执行混合检索
    # ======================================

    results = client.hybrid_search(

        collection_name=COLLECTION_NAME,

        reqs=[
            dense_request,
            sparse_request
        ],

        ranker=ranker,

        limit=top_k,

        output_fields=[
            "text",
            "metadata"
        ]
    )

    # ======================================
    # 4.8 整理检索结果
    # ======================================

    return format_search_results(results)


# ==========================================
# 5. 格式化检索结果
# ==========================================

def format_search_results(results):

    knowledge_list = []

    if not results:
        return knowledge_list

    # hybrid_search 返回的是二维结果
    # 当前只有一个查询，因此取 results[0]

    for hit in results[0]:

        # 获取文档实体
        entity = hit.get(
            "entity",
            {}
        )

        # 获取原始文本
        content = entity.get(
            "text",
            hit.get("text", "")
        )

        # 获取元数据
        metadata = entity.get(
            "metadata",
            hit.get("metadata", {})
        ) or {}

        # 获取融合得分
        score = hit.get(
            "distance",
            hit.get("score")
        )

        knowledge_list.append({

            "id": hit.get(
                "id",
                entity.get("id")
            ),

            "content": content,

            "source": metadata.get(
                "source",
                ""
            ),

            "category": metadata.get(
                "category",
                ""
            ),

            "chunk_index": metadata.get(
                "chunk_index",
                -1
            ),

            "score": (
                float(score)
                if score is not None
                else None
            )

        })

    return knowledge_list


# ==========================================
# 6. 对外提供统一检索接口
# ==========================================

def retrieve_knowledge(
        query: str,
        k: int = DEFAULT_TOP_K
):

    return hybrid_search(
        query=query,
        top_k=k
    )
