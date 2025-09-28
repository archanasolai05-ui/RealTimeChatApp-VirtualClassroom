package com.chatapp.adapter;

public class WebSocketAdapter implements ClientAdapter {

    private final String userName;

    public WebSocketAdapter(String userName) {
        this.userName = userName;
    }

    @Override
    public void sendMessage(String message) {
        System.out.println("[WebSocket][" + userName + "] " + message);
    }
}
