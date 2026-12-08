import pytest

from app.rag.document_loader import load_documents
def test_dataloader():
    documents = load_documents();
    for document in documents:
        print(document.metadata)
# python -m pytest test/rag/test_dataloader.py -v -s