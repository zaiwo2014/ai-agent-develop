package cn.leung.ai.springaialibabamulti.agent.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class DateTimeTools {

    @Tool(description = "获取服务器当前的日期和时间")
    public String getCurrentDateTime() {
        log.info("调用了日期类工具");
        return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }

}