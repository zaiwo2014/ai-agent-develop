package cn.leung.ai.springaialibabamulti.controller;

import cn.leung.ai.springaialibabamulti.agent.LLMWithMemory;
import cn.leung.ai.springaialibabamulti.util.dto.ChatMessageDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Controller
public class ChatController {

    @Resource
    private LLMWithMemory llmWithMemory;

    @Resource
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/send")
    public void sendMessage(@Payload ChatMessageDTO message) throws Exception {
        String conversationId = message.getConversationId();
        String destination = "/topic/messages/" + conversationId;
        AtomicInteger sequence = new AtomicInteger(0);
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        // 发送流式开始消息
        ChatMessageDTO startMsg = new ChatMessageDTO();
        startMsg.setType("stream-start");
        startMsg.setSequence(sequence.getAndIncrement());
        startMsg.setSender("AI");
        startMsg.setTime(time);
        messagingTemplate.convertAndSend(destination, startMsg);

        // 调用流式方法并处理每个chunk
        llmWithMemory.chatStream(message.getContent(), conversationId)
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(chunk -> {
                    ChatMessageDTO chunkMsg = new ChatMessageDTO();
                    chunkMsg.setType("stream-chunk");
                    chunkMsg.setSequence(sequence.getAndIncrement());
                    chunkMsg.setContent(chunk);
                    chunkMsg.setSender("AI");
                    chunkMsg.setTime(time);
                    messagingTemplate.convertAndSend(destination, chunkMsg);
                })
                .doOnError(error -> {
                    log.error("流式处理错误", error);
                    ChatMessageDTO errorMsg = new ChatMessageDTO();
                    errorMsg.setType("error");
                    errorMsg.setSequence(sequence.getAndIncrement());
                    errorMsg.setContent("处理出错: " + error.getMessage());
                    errorMsg.setSender("AI");
                    errorMsg.setTime(time);
                    messagingTemplate.convertAndSend(destination, errorMsg);
                })
                .doOnComplete(() -> {
                    ChatMessageDTO endMsg = new ChatMessageDTO();
                    endMsg.setType("stream-end");
                    endMsg.setSequence(sequence.getAndIncrement());
                    endMsg.setSender("AI");
                    endMsg.setTime(time);
                    messagingTemplate.convertAndSend(destination, endMsg);
                })
                .subscribe();
    }
}