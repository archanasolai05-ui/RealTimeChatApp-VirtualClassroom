package com.chatapp.app;

import com.chatapp.adapter.ClientAdapter;
import com.chatapp.adapter.HttpAdapter;
import com.chatapp.adapter.WebSocketAdapter;
import com.chatapp.exception.ChatRoomNotFoundException;
import com.chatapp.exception.UserAlreadyExistsException;
import com.chatapp.exception.UserNotFoundException;
import com.chatapp.service.ChatService;

import java.util.Scanner;

public class ChatApplication {

    private static final ChatService chatService = new ChatService();

    public static void main(String[] args) {

        System.out.println("=== Welcome to Real-Time Chat Application ===");
        System.out.println("Commands:");
        System.out.println("join <roomId> <username> <protocol:websocket|http>");
        System.out.println("leave <roomId> <username>");
        System.out.println("send <roomId> <username> <message>");
        System.out.println("private <roomId> <sender> <recipient> <message>");
        System.out.println("exit");

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.print("\n> ");
            String input = scanner.nextLine();
            if (input.trim().isEmpty()) continue;

            String[] parts = input.split(" ", 4);
            String command = parts[0].toLowerCase();

            try {
                switch (command) {
                    case "join":
                        if (parts.length < 4) {
                            System.out.println("Usage: join <roomId> <username> <protocol:websocket|http>");
                            break;
                        }
                        String joinRoomId = parts[1];
                        String joinUser = parts[2];
                        String protocol = parts[3].toLowerCase();
                        ClientAdapter adapter = getClientAdapter(protocol, joinUser);
                        chatService.joinRoom(joinRoomId, joinUser, adapter);
                        System.out.printf("User %s joined room %s using %s protocol.%n", joinUser, joinRoomId, protocol);
                        break;

                    case "leave":
                        if (parts.length < 3) {
                            System.out.println("Usage: leave <roomId> <username>");
                            break;
                        }
                        chatService.leaveRoom(parts[1], parts[2]);
                        System.out.printf("User %s left room %s.%n", parts[2], parts[1]);
                        break;

                    case "send":
                        if (parts.length < 4) {
                            System.out.println("Usage: send <roomId> <username> <message>");
                            break;
                        }
                        String[] sendParts = input.split(" ", 4);
                        chatService.sendMessage(sendParts[1], sendParts[2], sendParts[3]);
                        break;

                    case "private":
                        if (parts.length < 5) {
                            System.out.println("Usage: private <roomId> <sender> <recipient> <message>");
                            break;
                        }
                        // We need to split manually because message may contain spaces
                        String[] privateParts = input.split(" ", 5);
                        chatService.sendPrivateMessage(privateParts[1], privateParts[2], privateParts[3], privateParts[4]);
                        break;

                    case "exit":
                        System.out.println("Exiting application...");
                        running = false;
                        break;

                    default:
                        System.out.println("Unknown command: " + command);
                }
            } catch (UserAlreadyExistsException | UserNotFoundException | ChatRoomNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
                e.printStackTrace();
            }
        }
        scanner.close();
    }

    private static ClientAdapter getClientAdapter(String protocol, String username) {
        switch (protocol) {
            case "websocket":
                return new WebSocketAdapter(username);
            case "http":
                return new HttpAdapter(username);
            default:
                System.out.println("Unknown protocol, defaulting to WebSocket.");
                return new WebSocketAdapter(username);
        }
    }
}
