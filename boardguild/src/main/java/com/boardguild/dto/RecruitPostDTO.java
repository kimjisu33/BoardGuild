package com.boardguild.dto;

import java.time.LocalDateTime;
import java.util.List;

public class RecruitPostDTO {
    private long id;
    private long authorId;
    private String authorName;
    private Long groupId;
    private String groupName;
    private String postType; // GUILD_RECRUIT, PARTY_RECRUIT
    private String title;
    private String content;
    private int recruitSlots;
    private String status; // OPEN, CLOSED
    private LocalDateTime createdAt;
    private List<String> keywords;
    private int approvedCount;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getAuthorId() { return authorId; }
    public void setAuthorId(long authorId) { this.authorId = authorId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public String getPostType() { return postType; }
    public void setPostType(String postType) { this.postType = postType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getRecruitSlots() { return recruitSlots; }
    public void setRecruitSlots(int recruitSlots) { this.recruitSlots = recruitSlots; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
    public int getApprovedCount() {
        return approvedCount;
    }

    public void setApprovedCount(int approvedCount) {
        this.approvedCount = approvedCount;
    }
}