package com.chatapp.service;

import com.chatapp.adapter.ClientAdapter;
import com.chatapp.exception.ChatRoomNotFoundException;
import com.chatapp.exception.UserAlreadyExistsException;
import com.chatapp.exception.UserNotFoundException;
import com.chatapp.manager.ChatRoomManager;
import com.chatapp.model.ChatRoom;
import com.chatapp.model.User;

public class ChatService {

    private final ChatRoomManager chatRoomManager;

    public ChatService() {
        this.chatRoomManager = ChatRoomManager.getInstance();
    }

    // User joins a room (creates if absent)
    public void joinRoom(String roomId, String userName, ClientAdapter adapter) throws UserAlreadyExistsException {
        ChatRoom room = chatRoomManager.getOrCreateRoom(roomId);
        User user = new User(userName, adapter);
        room.join(user);
    }

    // User leaves a room
    public void leaveRoom(String roomId, String userName) throws ChatRoomNotFoundException, UserNotFoundException {
        ChatRoom room = chatRoomManager.getRoom(roomId);
        User user = new User(userName, null);
        room.leave(user);
    }

    // Send message to room
    public void sendMessage(String roomId, String userName, String content) throws ChatRoomNotFoundException, UserNotFoundException {
        ChatRoom room = chatRoomManager.getRoom(roomId);
        User user = new User(userName, null);
        room.sendMessage(user, content);
    }

    // Send private message to another user in the same room
    public void sendPrivateMessage(String roomId, String senderName, String recipientName, String content) throws ChatRoomNotFoundException, UserNotFoundException {
        ChatRoom room = chatRoomManager.getRoom(roomId);
        User sender = new User(senderName, null);
        room.sendPrivateMessage(sender, recipientName, content);
    }
}
