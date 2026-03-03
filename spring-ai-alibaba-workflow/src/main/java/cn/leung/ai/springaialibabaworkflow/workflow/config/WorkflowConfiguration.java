package cn.leung.ai.springaialibabaworkflow.workflow.config;

import cn.leung.ai.springaialibabaworkflow.workflow.node.ConditionEvaluatorNode;
import cn.leung.ai.springaialibabaworkflow.workflow.node.QueryExpanderNode;
import cn.leung.ai.springaialibabaworkflow.workflow.node.TextProcessorNode;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncNodeActionWithConfig;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.action.AsyncEdgeAction.edge_async;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

@Configuration
public class WorkflowConfiguration {

    @Bean
    public StateGraph customWorkflowGraph(ChatClient.Builder chatClientBuilder) throws GraphStateException {
        // 定义状态管理策略
        KeyStrategyFactory keyStrategyFactory = () -> {
            HashMap<String, KeyStrategy> strategies = new HashMap<>();
            strategies.put("query", new ReplaceStrategy());
            strategies.put("processed_text", new ReplaceStrategy());
            strategies.put("queryVariants", new ReplaceStrategy());
            strategies.put("final_result", new ReplaceStrategy());
            return strategies;
        };

        // 构建 StateGraph
        StateGraph graph = new StateGraph(keyStrategyFactory);

        // 添加自定义 Node
        graph.addNode("processor", node_async(new TextProcessorNode()));
        graph.addNode("queryExpander", AsyncNodeActionWithConfig.node_async(new QueryExpanderNode(chatClientBuilder)));
        graph.addNode("condition", node_async(new ConditionEvaluatorNode()));

        // 定义边（流程连接）
        graph.addEdge(StateGraph.START, "processor");
        graph.addEdge("processor", "queryExpander");
        graph.addEdge("queryExpander", "condition");

        // 条件边：根据 condition node 的结果路由
        graph.addConditionalEdges(
                "condition",
                edge_async(state -> state.value("_condition_result", "default")),
                Map.of(
                        "error_handling", StateGraph.END, // 错误处理，直接结束
                        "data_processing", StateGraph.END, // 数据处理，直接结束
                        "report_generation", StateGraph.END, // 报告生成，直接结束
                        "default", StateGraph.END // 默认情况，直接结束
                )
        );

        return graph;
    }
}