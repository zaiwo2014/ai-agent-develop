package cn.leung.ai.springaialibabamulti.agent.tool;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class CalculateTools {

    @Tool(description = "计算加法任务")
    String addTask(int a, int b) {
        return String.valueOf(a + b);
    }

    @Tool(description = "计算减法任务")
    String subtractTask(int a, int b) {
        return String.valueOf(a - b);
    }


}
