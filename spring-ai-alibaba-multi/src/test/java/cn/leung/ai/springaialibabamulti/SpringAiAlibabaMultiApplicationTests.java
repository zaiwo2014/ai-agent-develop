package cn.leung.ai.springaialibabamulti;

import cn.leung.ai.springaialibabamulti.agent.LLMWithMemory;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
class SpringAiAlibabaMultiApplicationTests {

    @Resource
    private LLMWithMemory llmWithMemory;


    @Test
    void contextLoads() throws GraphRunnerException {

        String chat = llmWithMemory.chat("你好,我叫 BOB", "12345a");
        log.info("第一次回答: {}", chat);
        String chat2 = llmWithMemory.chat("请问我叫什么名字?", "12345a");
        log.info("第二次回答: {}", chat2);
    }

}
