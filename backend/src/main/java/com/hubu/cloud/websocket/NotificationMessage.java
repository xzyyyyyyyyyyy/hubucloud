package com.hubu.cloud.websocket;

public class NotificationMessage {
    private String type;
    private String content;
    private Long toUserId;
    // getter/setter
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getToUserId() { return toUserId; }
    public void setToUserId(Long toUserId) { this.toUserId = toUserId; }
}
