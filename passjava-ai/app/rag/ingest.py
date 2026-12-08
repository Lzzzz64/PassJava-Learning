
from app.rag.document_loader import load_documents

from app.rag.text_splitter import split_documents

from app.rag.vector_store import create_vector_store


def build_knowledge_base(rebuild=False):

    # ======================================
    # 1. 加载原始文档
    # ======================================

    documents = load_documents()

    if not documents:

        raise RuntimeError(
            "知识库中没有找到任何文档"
        )

    # ======================================
    # 2. 文本切分
    # ======================================

    chunks = split_documents(documents)

    if not chunks:

        raise RuntimeError(
            "文档切分结果为空"
        )

    # ======================================
    # 3. 写入 Milvus
    # ======================================

    vector_store = create_vector_store(
        chunks=chunks,
        rebuild=rebuild
    )

    print("\n========== 知识库构建完成 ==========")

    print("原始文档数量：", len(documents))

    print("Chunk 数量：", len(chunks))

    return vector_store
