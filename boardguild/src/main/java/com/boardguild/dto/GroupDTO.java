package com.boardguild.dto;

import java.time.LocalDateTime;

public class GroupDTO {
    private long id;
    private long ownerId;
    private String groupType; // GUILD, PARTY
    private String name;
    private String region;
    private int maxMembers;
    private int approvedCount; // JOIN/COUNT 집계용
    private String status; // OPEN, CLOSED, FINISHED
    private String description;
    private LocalDateTime createdAt;

    public GroupDTO() {}
    
    
    public GroupDTO(long id, long ownerId, String groupType, String name, String region, int maxMembers,
			int approvedCount, String status, String description, LocalDateTime createdAt) {
		super();
		this.id = id;
		this.ownerId = ownerId;
		this.groupType = groupType;
		this.name = name;
		this.region = region;
		this.maxMembers = maxMembers;
		this.approvedCount = approvedCount;
		this.status = status;
		this.description = description;
		this.createdAt = createdAt;
	}


	public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getOwnerId() { return ownerId; }
    public void setOwnerId(long ownerId) { this.ownerId = ownerId; }
    public String getGroupType() { return groupType; }
    public void setGroupType(String groupType) { this.groupType = groupType; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public int getMaxMembers() { return maxMembers; }
    public void setMaxMembers(int maxMembers) { this.maxMembers = maxMembers; }
    public int getApprovedCount() { return approvedCount; }
    public void setApprovedCount(int approvedCount) { this.approvedCount = approvedCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}