package com.boardguild.dto;

import java.time.LocalDateTime;

public class UserDTO {
    private long id;
    private String email;
    private String passwordHash;
    private String name;
    private String region;
    private String createdAt;

    public UserDTO() {}
    public UserDTO(long id, String email, String passwordHash, String name, String region, String createdAt) {
    	super();
    	this.id=id;
    	this.email=email;
    	this.passwordHash = passwordHash;
    	this.name= name;
    	this.createdAt =createdAt;
    	
    }
    
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}