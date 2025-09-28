package com.chatapp.model;

import com.chatapp.adapter.ClientAdapter;
import com.chatapp.observer.Observer;

public class User implements Observer {
    private final String username;
    private final ClientAdapter clientAdapter;

    public User(String username, ClientAdapter clientAdapter) {
        this.username = username;
        this.clientAdapter = clientAdapter;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void update(String message) {
        clientAdapter.sendMessage(message);
    }
}
