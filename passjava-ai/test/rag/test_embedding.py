import pytest

from app.rag.document_loader import load_documents
from app.rag.text_splitter import split_documents
from app.rag.embedding import BGEM3Embeddings
def test_embedding():

    embeddings = BGEM3Embeddings()
    documents = [
        "HashMap 的扩容机制是什么？",
        "Redis 缓存穿透是什么？"
    ]

    result = embeddings.embed_documents(documents)
    print(result)


# python -m pytest test/rag/test_embedding.py -v -s