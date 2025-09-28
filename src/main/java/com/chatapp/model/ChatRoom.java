package com.chatapp.model;

import com.chatapp.observer.Observable;
import com.chatapp.observer.Observer;
import com.chatapp.exception.UserAlreadyExistsException;
import com.chatapp.exception.UserNotFoundException;

import java.util.*;

public class ChatRoom implements Observable {

    private final String roomId;
    private final List<Observer> observers;
    private final Map<String, User> activeUsers;
    private final List<Message> messageHistory;

    public ChatRoom(String roomId) {
        this.roomId = roomId;
        this.observers = new ArrayList<>();
        this.activeUsers = new HashMap<>();
        this.messageHistory = new ArrayList<>();
    }

    public String getRoomId() {
        return roomId;
    }

    @Override
    public synchronized void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public synchronized void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public synchronized void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }

    public synchronized void join(User user) throws UserAlreadyExistsException {
        if (activeUsers.containsKey(user.getUsername())) {
            throw new UserAlreadyExistsException("User " + user.getUsername() + " already in room " + roomId);
        }
        activeUsers.put(user.getUsername(), user);
        addObserver(user);
        String joinMsg = String.format("%s joined the room.", user.getUsername());
        notifyObservers(joinMsg);
        sendActiveUsersList();
        sendHistory(user);
    }

    public synchronized void leave(User user) throws UserNotFoundException {
        if (!activeUsers.containsKey(user.getUsername())) {
            throw new UserNotFoundException("User " + user.getUsername() + " not found in room " + roomId);
        }
        activeUsers.remove(user.getUsername());
        removeObserver(user);
        String leaveMsg = String.format("%s left the room.", user.getUsername());
        notifyObservers(leaveMsg);
        sendActiveUsersList();
    }

    public synchronized void sendMessage(User sender, String content) {
        Message message = new Message(sender.getUsername(), content);
        messageHistory.add(message);
        notifyObservers(message.formatted());
    }

    public synchronized void sendPrivateMessage(User sender, String recipientName, String content) throws UserNotFoundException {
        User recipient = activeUsers.get(recipientName);
        if (recipient == null) {
            throw new UserNotFoundException("Recipient " + recipientName + " not found in room " + roomId);
        }
        String privateMsg = String.format("[Private] %s to %s: %s", sender.getUsername(), recipientName, content);
        recipient.update(privateMsg);
        sender.update(privateMsg); // also notify sender
    }

    private synchronized void sendActiveUsersList() {
        String usersList = "Active users: " + String.join(", ", activeUsers.keySet());
        notifyObservers(usersList);
    }

    private synchronized void sendHistory(User user) {
        if (messageHistory.isEmpty()) {
            user.update("No message history.");
            return;
        }
        user.update("Message History:");
        for (Message msg : messageHistory) {
            user.update(msg.formatted());
        }
    }
}
