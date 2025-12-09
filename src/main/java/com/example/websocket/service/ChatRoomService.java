package com.example.websocket.service;

import com.example.websocket.exception.ResourceNotFoundException;
import com.example.websocket.model.ChatRoom;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ChatRoomService {
    private final Map<String, ChatRoom> chatRooms = new ConcurrentHashMap<>() ;
    private final Map<String, Map<String,String>> userRoomMapping = new ConcurrentHashMap<>() ;

    //Get all list room, sorted to time decrease
    public List<ChatRoom> getChatRooms() {
        return chatRooms.values().stream()
                .sorted(Comparator.comparingLong(ChatRoom::getCreateAt).reversed())
                .collect(Collectors.toList());
    }
    // Create new room
    public ChatRoom CreateRoom(ChatRoom chatRoom) {
        chatRoom.setId(UUID.randomUUID().toString());
        chatRoom.setCreateAt(System.currentTimeMillis());
        chatRooms.put(chatRoom.getId(), chatRoom);
        return chatRoom;
    }
    //Get information to ID
    public ChatRoom getRoomById(String roomId){
        ChatRoom chatRoom = chatRooms.get(roomId);
        if(chatRoom == null){
            throw new ResourceNotFoundException("Room not found with id :"+ roomId);
        }
        return chatRoom;
    }
    public void addUserToRoom(String roomId, String username) {
        ChatRoom room = getRoomById(roomId);
        System.out.println("Before adding user: " + username + " to room: " + roomId +
                ", active users count: " + room.getUserCount());
        room.addUser(username);
        System.out.println("After adding user: " + username + " to room: " + roomId +
                ", active users count: " + room.getUserCount());
        userRoomMapping.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>())
                .put(username, roomId);
    }

    public void removeUserFromRoom(String roomId, String username) {
        ChatRoom room=getRoomById(roomId);
        room.removeUser(username);
        if(userRoomMapping.containsKey(roomId)){
            userRoomMapping.get(roomId).remove(username);
        }
    }
    //Get quantity people in each room
    public Map<String, Integer> getUserCountByRoom() {
        Map<String, Integer> roomStats  = new HashMap<>() ;
//        chatRooms.values().forEach(room -> stats.put(room.getName(), room.getUserCount()));
//        stats.forEach((roomName, userCount) ->
//                System.out.println("Phòng: " + roomName + " - Số người dùng: " + userCount)
//        );
        chatRooms.forEach((roomId, room) -> {
            roomStats.put(room.getName(), room.getUserCount());
        });
        return roomStats ;
    }
}
