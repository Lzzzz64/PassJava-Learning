import pytest

from app.rag.document_loader import load_documents
from app.rag.text_splitter import split_documents

def test_text_splitter():
    documents = load_documents()
    chunks = split_documents(documents)

    print(chunks[0].metadata)

# python -m pytest test/rag/test_text_splitter.py -v -s