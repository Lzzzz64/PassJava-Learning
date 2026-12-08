import pytest


from app.rag.retriever import retrieve_knowledge
def test_retrieval():

    query = "HashMap 是如何解决哈希冲突的？"

    print("=" * 60)
    print("用户问题：", query)
    print("=" * 60)

    results = retrieve_knowledge(
        query=query,
        k=3
    )

    print(f"\n检索到 {len(results)} 条知识\n")

    for index, item in enumerate(results, start=1):

        print(f"========== 结果 {index} ==========")

        print("ID：", item["id"])

        print("内容：", item["content"])

        print("来源：", item["source"])

        print("分类：", item["category"])

        print("切片编号：", item["chunk_index"])

        print("RRF 得分：", item["score"])

        print()


# python -m pytest test/rag/test_retrieval.py -v -s