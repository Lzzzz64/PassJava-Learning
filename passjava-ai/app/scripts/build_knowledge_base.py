import argparse

from app.rag.ingest import build_knowledge_base


if __name__ == "__main__":

    parser = argparse.ArgumentParser()

    parser.add_argument(
        "--rebuild",
        action="store_true",
        help="删除旧集合并重新构建知识库"
    )

    args = parser.parse_args()

    build_knowledge_base(
        rebuild=args.rebuild
    )

    # python -m app.scripts.build_knowledge_base --rebuild