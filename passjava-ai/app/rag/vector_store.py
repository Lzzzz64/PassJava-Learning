
import os

from pymilvus import (
    MilvusClient,
    DataType
)

from app.rag.embedding import BGEM3Embeddings


# ==========================================
# 1. Milvus 配置
# ==========================================

MILVUS_URI = os.getenv(
    "MILVUS_URI",
    "http://localhost:19530"
)

COLLECTION_NAME = os.getenv(
    "MILVUS_COLLECTION",
    "passjava_knowledge"
)

DENSE_DIM = 1024


# ==========================================
# 2. 初始化 Embedding
# ==========================================

_embedding = None


def get_embeddings():

    global _embedding

    if _embedding is None:
        _embedding = BGEM3Embeddings()

    return _embedding


# ==========================================
# 3. 连接 Milvus
# ==========================================

_client = None


def get_milvus_client():

    global _client

    if _client is None:

        _client = MilvusClient(
            uri=MILVUS_URI
        )

        print("Milvus 连接成功！")

    return _client

_vector_store = None


def get_vector_store():

    global _vector_store

    if _vector_store is None:

        _vector_store = load_vector_store()

    return _vector_store

# ==========================================
# 4. 创建 Collection
# ==========================================

def create_collection(rebuild=False):

    client = get_milvus_client()

    # 已存在则根据参数决定是否重建
    if client.has_collection(COLLECTION_NAME):

        if not rebuild:
            print("Collection 已存在")
            return

        client.drop_collection(COLLECTION_NAME)

        print("旧 Collection 已删除")

    # 创建 Schema
    schema = client.create_schema(
        auto_id=True,
        enable_dynamic_field=False
    )

    schema.add_field(
        field_name="id",
        datatype=DataType.INT64,
        is_primary=True
    )

    schema.add_field(
        field_name="text",
        datatype=DataType.VARCHAR,
        max_length=65535
    )

    schema.add_field(
        field_name="metadata",
        datatype=DataType.JSON
    )

    schema.add_field(
        field_name="dense_vector",
        datatype=DataType.FLOAT_VECTOR,
        dim=DENSE_DIM
    )

    schema.add_field(
        field_name="sparse_vector",
        datatype=DataType.SPARSE_FLOAT_VECTOR
    )

    # 创建索引
    index_params = client.prepare_index_params()

    index_params.add_index(
        field_name="dense_vector",
        index_type="AUTOINDEX",
        metric_type="COSINE"
    )

    index_params.add_index(
        field_name="sparse_vector",
        index_type="SPARSE_INVERTED_INDEX",
        metric_type="IP"
    )

    # 创建 Collection
    client.create_collection(
        collection_name=COLLECTION_NAME,
        schema=schema,
        index_params=index_params
    )

    print("Collection 创建成功！")


# ==========================================
# 5. 插入文档
# ==========================================

def insert_chunks(chunks):

    if not chunks:
        return

    client = get_milvus_client()

    embeddings = get_embeddings()

    # 提取文本
    texts = [
        doc.page_content
        for doc in chunks
    ]

    # 获取 Dense + Sparse
    vectors = embeddings.encode_hybrid(texts)

    dense_vectors = vectors["dense_vectors"]
    sparse_vectors = vectors["sparse_vectors"]

    # 组装 Milvus 数据
    rows = []

    for i, doc in enumerate(chunks):

        rows.append({

            "text": doc.page_content,

            "metadata": doc.metadata,

            "dense_vector": dense_vectors[i],

            "sparse_vector": {
                int(k): float(v)
                for k, v in sparse_vectors[i].items()
            }

        })

    # 插入数据
    result = client.insert(
        collection_name=COLLECTION_NAME,
        data=rows
    )

    print(
        f"成功插入 {result['insert_count']} 条知识数据"
    )


# ==========================================
# 6. 初始化知识库
# ==========================================

def create_vector_store(
        chunks,
        rebuild=False
):

    create_collection(rebuild=rebuild)

    insert_chunks(chunks)

    return get_milvus_client()


# ==========================================
# 7. 加载已有知识库
# ==========================================

def load_vector_store():

    client = get_milvus_client()

    if not client.has_collection(COLLECTION_NAME):

        raise RuntimeError(
            f"Collection 不存在：{COLLECTION_NAME}"
        )

    client.load_collection(COLLECTION_NAME)

    print("知识库加载成功！")

    return client
