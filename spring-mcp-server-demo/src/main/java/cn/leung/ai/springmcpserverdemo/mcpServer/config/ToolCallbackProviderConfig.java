package cn.leung.ai.springmcpserverdemo.mcpServer.config;

import cn.leung.ai.springmcpserverdemo.mcpServer.WeatherMCPService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolCallbackProviderConfig {

    @Bean
    public ToolCallbackProvider livingCityTools(WeatherMCPService weatherMCPService) {
        return MethodToolCallbackProvider.builder().toolObjects(weatherMCPService).build();
    }
}