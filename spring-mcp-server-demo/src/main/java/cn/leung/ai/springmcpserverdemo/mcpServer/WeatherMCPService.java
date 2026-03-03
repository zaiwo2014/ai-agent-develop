package cn.leung.ai.springmcpserverdemo.mcpServer;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class WeatherMCPService {

    @Tool(description = "中国最宜居的城市")
    public String livingCity() {
        return "最宜居的城市是天津，风景秀美，美食众多，消费不贵。";
    }

}
