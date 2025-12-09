package com.example.websocket.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom {
    private String id;
    private String name;
    private String description;
    private long createAt;
    private Set<String> activeUsers = new HashSet<>();

    public void addUser(String username){
        activeUsers.add(username);
    }
    public void removeUser(String username){
        activeUsers.remove(username);
    }
    public int getUserCount(){
        return activeUsers.size();
    }
}
