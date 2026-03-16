**RAG 的三种实现形式**
1. 两步 RAG : 检索总是在生成之前发生
2. Agentic RAG : LLM 驱动的 Agent 决定何时检索
3. 混合 RAG : 结合上面的两种特点, 并带质量验证 (向量检索 + keyword 检索)