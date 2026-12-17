
from langchain.agents import create_agent

from langchain.agents.middleware import (
    ModelCallLimitMiddleware,
    ToolCallLimitMiddleware
)

from langgraph.checkpoint.memory import InMemorySaver

from app.agents.context import AdvisorContext

from app.agents.tools import create_advisor_tools

from app.prompts.advisor import ADVISOR_SYSTEM_PROMPT


def create_advisor_agent(llm):

    # 1. 创建工具集合
    tools = create_advisor_tools(llm)

    # 2. 创建内存检查点
    checkpointer = InMemorySaver()

    # 3. 创建 Agent
    agent = create_agent(

        model=llm,

        tools=tools,

        system_prompt=ADVISOR_SYSTEM_PROMPT,

        context_schema=AdvisorContext,

        checkpointer=checkpointer,

        middleware=[

            # 每轮 Agent 最多调用6次模型
            ModelCallLimitMiddleware(
                run_limit=6,
                exit_behavior="end"
            ),

            # 每轮最多调用8次工具
            ToolCallLimitMiddleware(
                run_limit=8,
                exit_behavior="continue"
            ),

            # 每轮最多生成一个批次的专项题
            ToolCallLimitMiddleware(
                tool_name="generate_practice",
                run_limit=1,
                exit_behavior="continue"
            ),

            # 每轮最多进行一次用户画像分析
            ToolCallLimitMiddleware(
                tool_name="analyze_user_profile",
                run_limit=1,
                exit_behavior="continue"
            )
        ]
    )

    return agent
