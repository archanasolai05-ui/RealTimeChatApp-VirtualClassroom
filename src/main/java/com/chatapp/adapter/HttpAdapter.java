package com.chatapp.adapter;

public class HttpAdapter implements ClientAdapter {

    private final String userName;

    public HttpAdapter(String userName) {
        this.userName = userName;
    }

    @Override
    public void sendMessage(String message) {
        System.out.println("[HTTP][" + userName + "] " + message);
    }
}
