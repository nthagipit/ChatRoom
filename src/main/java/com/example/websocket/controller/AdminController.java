package com.example.websocket.controller;

import com.example.websocket.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    @Autowired
    private ChatRoomService chatRoomService;

    @GetMapping("/stats")
    public Map<String, Integer> getRoomStatistics() {
        return chatRoomService.getUserCountByRoom();
    }
}
