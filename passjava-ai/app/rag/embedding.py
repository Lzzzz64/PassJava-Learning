
import os
from typing import List, Dict, Any

import torch
from FlagEmbedding import BGEM3FlagModel
from langchain_core.embeddings import Embeddings
from dotenv import load_dotenv

load_dotenv()


class BGEM3Embeddings(Embeddings):

    def __init__(
            self,
            model_name="BAAI/bge-m3",
            batch_size=12
    ):

        self.device = (
            "cuda"
            if torch.cuda.is_available()
            else "cpu"
        )

        self.batch_size = batch_size

        model_path = os.getenv(
            "BGE_MODEL_PATH",
            model_name
        )

        if os.path.isdir(model_path) is False:
            raise FileNotFoundError(
                f"BGE 模型目录不存在：{model_path}"
            )

        print("正在加载 BGE-M3...")
        print("模型路径：", model_path)
        print("运行设备：", self.device)

        self.model = BGEM3FlagModel(
            model_path,
            use_fp16=(self.device == "cuda"),
            device=self.device
        )

        print("BGE-M3 加载成功！")

    # ======================================
    # 1. LangChain 标准接口：Dense
    # ======================================

    def embed_documents(
            self,
            texts: List[str]
    ) -> List[List[float]]:

        result = self.model.encode(
            texts,
            batch_size=self.batch_size,
            max_length=8192,
            return_dense=True,
            return_sparse=False,
            return_colbert_vecs=False
        )

        return result["dense_vecs"].tolist()

    def embed_query(self, text: str) -> List[float]:

        result = self.model.encode(
            [text],
            batch_size=1,
            max_length=8192,
            return_dense=True,
            return_sparse=False,
            return_colbert_vecs=False
        )

        return result["dense_vecs"][0].tolist()

    # ======================================
    # 2. 自定义接口：Dense + Sparse
    # ======================================

    def encode_hybrid(
            self,
            texts: List[str]
    ) -> Dict[str, Any]:

        if not texts:
            return {
                "dense_vectors": [],
                "sparse_vectors": []
            }

        result = self.model.encode(
            texts,
            batch_size=self.batch_size,
            max_length=8192,
            return_dense=True,
            return_sparse=True,
            return_colbert_vecs=False
        )

        return {
            "dense_vectors": result["dense_vecs"].tolist(),
            "sparse_vectors": result["lexical_weights"]
        }

    # ======================================
    # 3. 混合查询向量化
    # ======================================

    def encode_query_hybrid(
            self,
            text: str
    ) -> Dict[str, Any]:

        result = self.encode_hybrid([text])

        return {
            "dense_vector": result["dense_vectors"][0],
            "sparse_vector": result["sparse_vectors"][0]
        }
