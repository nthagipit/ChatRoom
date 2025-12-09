package com.example.websocket.controller;

import com.example.websocket.model.ChatMessage;
import com.example.websocket.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.UUID;

@Controller
public class ChatController {
    @Autowired
    private  ChatRoomService chatRoomService;
    @Autowired
    private  SimpMessagingTemplate brokerMessagingTemplate;

    public ChatController(ChatRoomService chatRoomService, SimpMessagingTemplate brokerMessagingTemplate) {
        this.chatRoomService = chatRoomService;
        this.brokerMessagingTemplate = brokerMessagingTemplate;
    }

    @MessageMapping("/chat.sendMessage/{roomId}")
    @SendTo("/topic/public/{roomId}")
    public ChatMessage sendMessage(@DestinationVariable String roomId, @Payload ChatMessage chatMessage) {
        chatMessage.setRoomId(UUID.randomUUID().toString());
        chatMessage.setTimestamp(System.currentTimeMillis());
        return chatMessage;
    }

    @MessageMapping("/chat.addUser/{roomId}")
    @SendTo("/topic/public/{roomId}")
    public ChatMessage addUser(@DestinationVariable String roomId,@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor) {
        String username = chatMessage.getSender();
        System.out.println("User joining room: " + username + " to room: " + roomId);
        // Add username in web socket session
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("roomId", roomId);

        chatRoomService.addUserToRoom(roomId, chatMessage.getSender());
        brokerMessagingTemplate.convertAndSend("/topic/stats" , chatRoomService.getUserCountByRoom());
        chatMessage.setId(UUID.randomUUID().toString());
        chatMessage.setTimestamp(System.currentTimeMillis());
        return chatMessage;
    }
    @EventListener
    public void handleWebSocketDisconnetListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) headerAccessor.getSessionAttributes().get("username");
        String roomId = (String) headerAccessor.getSessionAttributes().get("roomId");

        if(username != null && roomId != null) {
            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setType(ChatMessage.MessageType.LEAVE);
            chatMessage.setSender(username);
            chatMessage.setRoomId(roomId);
            chatMessage.setId(UUID.randomUUID().toString());
            chatMessage.setTimestamp(System.currentTimeMillis());

            chatRoomService.removeUserFromRoom(roomId, username);
            brokerMessagingTemplate.convertAndSend("/topic/public/" + roomId, chatMessage);
            brokerMessagingTemplate.convertAndSend("/topic/stats" ,chatRoomService.getUserCountByRoom());
        }
    }
}
