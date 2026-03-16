package cn.leung.ai.springaialibabamulti.agent;

import cn.leung.ai.springaialibabamulti.agent.tool.CalculateTools;
import cn.leung.ai.springaialibabamulti.agent.tool.DateTimeTools;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.AgentTool;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
public class LLMWithMemory {

    @Resource
    private ChatModel chatModel;

    @Resource
    private CalculateTools calculateTools;

    @Resource
    private DateTimeTools dateTimeTools;

    private ReactAgent agent;

    @PostConstruct
    public void init() {
        // 创建子Agent
        ReactAgent mathAgent = ReactAgent.builder()
                .name("math_agent")
                .model(chatModel)
                .description("可以执行计算任务")
                .instruction("你是一个执行计算任务的智能体。请根据用户的提问进行回答。")
                .methodTools(calculateTools)
                .build();

        ReactAgent dateTimeAgent = ReactAgent.builder()
                .name("datetime_agent")
                .model(chatModel)
                .description("可以执行计算任务")
                .instruction("你是一个执行计算任务的智能体。请根据用户的提问进行回答。")
                .methodTools(dateTimeTools)
                .build();



        agent = ReactAgent.builder().name("llm").model(chatModel).saver(new MemorySaver()).systemPrompt(
                """
                你是一个多智能体聊天助手, 你管理以下智能体:
                1. math: 一个计算助手, 你管理一个计算助手, 该助手可以进行复杂的数学计算.
                2. current_time: 一个获取当前时间的助手, 该助手可以获取当前的日期和时间.
                
                请根据用户的问题, 使用管理的智能体进行回答.
                - 务必使用管理的智能体进行问题解决
                - 如果用户问题超出了管理的智能体的能力, 请使用默认的聊天助手进行回答
                    """
        ).tools(AgentTool.getFunctionToolCallback(mathAgent),AgentTool.getFunctionToolCallback(dateTimeAgent)).build();
    }

    public String chat(String message, String conversationId) throws GraphRunnerException {
        RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
        AssistantMessage result = agent.call(message, config);
        return result.getText();
    }

    public Flux<String> chatStream(String message, String conversationId) throws GraphRunnerException {
        RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
        AtomicReference<String> lastText = new AtomicReference<>("");
        return agent.stream(message, config)
                .filter(output -> output instanceof StreamingOutput<?>)
                .map(output -> (StreamingOutput<?>) output)
                .filter(streamingOutput -> streamingOutput.message() != null)
                .concatMap(streamingOutput -> {
                    if (streamingOutput.message().getMetadata().get("finishReason") != null && streamingOutput.message().getMetadata().get("finishReason").equals("STOP")) {
                        return Flux.empty();
                    }
                    String currentText = streamingOutput.message().getText();
                    String last = lastText.get();
                    if (currentText.equals(last)) {
                        return Flux.empty();
                    }
                    // 边界保护：如果currentText不以last开头，直接返回currentText
                    if (!currentText.startsWith(last)) {
                        lastText.set(currentText);
                        return Flux.just(currentText);
                    }
                    String delta = currentText.substring(last.length());
                    lastText.set(currentText);
                    return Flux.just(delta);
                });
    }

}
