package com.example.websocket.model;

import lombok.*;

import java.awt.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
   private String id;
   private String roomId;
   private String sender;
   private String content;
   private MessageType type;
   private long timestamp;

   public enum MessageType {
       CHAT,JOIN, LEAVE
   }
}
