package cn.leung.ai.springaialibabamulti.util.dto;

import lombok.Data;

@Data
public class ChatMessageDTO {

    private String sender;
    private String content;
    private String time;
    private String conversationId;
    private String type;
    private int sequence; // 添加序列号字段
}
