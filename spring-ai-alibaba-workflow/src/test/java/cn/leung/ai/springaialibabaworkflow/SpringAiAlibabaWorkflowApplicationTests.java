package cn.leung.ai.springaialibabaworkflow;

import com.alibaba.cloud.ai.graph.CompileConfig;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.NodeOutput;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

@SpringBootTest
class SpringAiAlibabaWorkflowApplicationTests {

    @Resource
    private StateGraph customWorkflowGraph;

    @Test
    void contextLoads() throws GraphStateException {

        CompiledGraph compiledGraph = customWorkflowGraph.compile(CompileConfig.builder().build());

        NodeOutput lastOutput = compiledGraph.stream(Map.of("input", "中国最美城市"))
                .doOnNext(output -> {
                    if (output instanceof StreamingOutput<?> streamingOutput) {
                        if (streamingOutput.message() != null) {
                            System.out.println("Output from node " + streamingOutput.node() + ": " + streamingOutput.message().getText());
                        } else {
                            System.out.println("Output from node " + streamingOutput.node() + " (no message)");
                        }
                    }
                })
                .blockLast();

        System.out.println(" 最终结果，包含所有节点状态： " + lastOutput.state().data());
    }

}
