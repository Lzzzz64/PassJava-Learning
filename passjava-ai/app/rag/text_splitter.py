
from langchain_text_splitters import RecursiveCharacterTextSplitter


def split_documents(documents):

    text_splitter = RecursiveCharacterTextSplitter(

        # 每个 Chunk 的目标最大长度
        chunk_size=500,

        # 相邻 Chunk 重叠长度
        chunk_overlap=80,

        # 尽量按照自然文本结构切分
        separators=[
            "\n\n",
            "\n",
            "。",
            "！",
            "？",
            "；",
            "，",
            " ",
            ""
        ],

        length_function=len
    )

    chunks = text_splitter.split_documents(documents)

    # 为每个 Chunk 添加序号
    for index, chunk in enumerate(chunks):

        chunk.metadata["chunk_index"] = index

    print(f"文档切分完成，共生成 {len(chunks)} 个 Chunk")

    return chunks
