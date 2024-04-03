package com.example.collegeromance.Chat;



public class ChatObject {
    private String message;
    private String senderId;
    private long timestamp;

    private String type;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }



    public ChatObject() {
    }

    public ChatObject(String message, String senderId, long timestamp , String type) {
        this.message = message;
        this.senderId = senderId;
        this.timestamp = timestamp;
        this.type=type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}