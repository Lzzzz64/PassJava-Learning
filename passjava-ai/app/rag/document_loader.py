
from pathlib import Path

from langchain_community.document_loaders import (
    DirectoryLoader,
    TextLoader
)

from langchain_core.documents import Document


# ==========================================
# 1. 知识库根目录
# ==========================================

PROJECT_ROOT = Path(__file__).resolve().parents[2]

KNOWLEDGE_BASE_DIR = PROJECT_ROOT / "app/knowledge_base"


# ==========================================
# 2. 加载指定目录下的 Markdown 文档
# ==========================================

def load_documents():

    documents = []

    # 遍历知识库中的各个分类目录
    for category_dir in KNOWLEDGE_BASE_DIR.iterdir():

        if not category_dir.is_dir():
            continue

        category = category_dir.name

        loader = DirectoryLoader(
            str(category_dir),
            glob="**/*.md",
            loader_cls=TextLoader,
            loader_kwargs={
                "encoding": "utf-8"
            },
            recursive=True,
            show_progress=True
        )

        category_documents = loader.load()

        # 添加分类信息
        for document in category_documents:

            document.metadata["category"] = category

        documents.extend(category_documents)

    print(f"成功加载 {len(documents)} 份文档")

    return documents
