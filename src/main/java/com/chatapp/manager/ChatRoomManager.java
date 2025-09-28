package com.chatapp.manager;

import com.chatapp.exception.ChatRoomNotFoundException;
import com.chatapp.model.ChatRoom;

import java.util.HashMap;
import java.util.Map;

public class ChatRoomManager {

    private static ChatRoomManager instance;

    private final Map<String, ChatRoom> chatRooms;

    private ChatRoomManager() {
        chatRooms = new HashMap<>();
    }

    public static synchronized ChatRoomManager getInstance() {
        if (instance == null) {
            instance = new ChatRoomManager();
        }
        return instance;
    }

    public synchronized ChatRoom getOrCreateRoom(String roomId) {
        return chatRooms.computeIfAbsent(roomId, ChatRoom::new);
    }

    public synchronized ChatRoom getRoom(String roomId) throws ChatRoomNotFoundException {
        ChatRoom room = chatRooms.get(roomId);
        if (room == null) {
            throw new ChatRoomNotFoundException("Chat room " + roomId + " does not exist.");
        }
        return room;
    }

    public synchronized void removeRoom(String roomId) throws ChatRoomNotFoundException {
        if (!chatRooms.containsKey(roomId)) {
            throw new ChatRoomNotFoundException("Chat room " + roomId + " does not exist.");
        }
        chatRooms.remove(roomId);
    }
}
