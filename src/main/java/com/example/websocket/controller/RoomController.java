package com.example.websocket.controller;

import com.example.websocket.model.ChatMessage;
import com.example.websocket.model.ChatRoom;
import com.example.websocket.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {
    @Autowired
    private ChatRoomService chatRoomService;

    @GetMapping
    public List<ChatRoom> getAllRooms() {
        return chatRoomService.getChatRooms();
    }

    @PostMapping
    public ChatRoom createRoom(@RequestBody ChatRoom chatRoom) {
        return chatRoomService.CreateRoom(chatRoom);
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<ChatRoom> getRoomById(@PathVariable String roomId) {
        ChatRoom room = chatRoomService.getRoomById(roomId);
        return ResponseEntity.ok(room);
    }
}
