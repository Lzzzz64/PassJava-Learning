
from unittest.mock import patch, MagicMock

from app.rag.retriever import retrieve_knowledge


def test_retrieve_knowledge():

    # ==========================================
    # 1. 模拟 Milvus 返回结果
    # ==========================================

    fake_results = [
        [
            {
                "id": 1,

                "distance": 0.0325,

                "entity": {
                    "text": "HashMap 默认负载因子为 0.75。",

                    "metadata": {
                        "source": "hashmap.md",
                        "category": "java",
                        "chunk_index": 2
                    }
                }
            }
        ]
    ]

    # ==========================================
    # 2. 模拟 MilvusClient
    # ==========================================

    fake_client = MagicMock()

    fake_client.hybrid_search.return_value = fake_results

    # ==========================================
    # 3. 模拟 Embedding
    # ==========================================

    fake_embeddings = MagicMock()

    fake_embeddings.encode_hybrid.return_value = {

        "dense_vectors": [
            [0.1] * 1024
        ],

        "sparse_vectors": [
            {
                12: 0.35,
                58: 0.82
            }
        ]
    }

    # ==========================================
    # 4. Mock 外部依赖
    # ==========================================

    with patch(
            "app.rag.retriever.get_vector_store",
            return_value=fake_client
    ), patch(
        "app.rag.retriever.get_embeddings",
        return_value=fake_embeddings
    ):

        # ======================================
        # 5. 执行检索
        # ======================================

        results = retrieve_knowledge(
            query="HashMap 的负载因子是什么？",
            k=3
        )

    # ==========================================
    # 6. 验证结果
    # ==========================================

    assert len(results) == 1

    assert results[0]["id"] == 1

    assert results[0]["content"] == (
        "HashMap 默认负载因子为 0.75。"
    )

    assert results[0]["source"] == "hashmap.md"

    assert results[0]["category"] == "java"

    assert results[0]["chunk_index"] == 2

    assert results[0]["score"] == 0.0325

    # ==========================================
    # 7. 验证依赖调用
    # ==========================================

    fake_embeddings.encode_hybrid.assert_called_once()

    fake_client.hybrid_search.assert_called_once()
