package com.portfolio.backend.dto;

import java.time.LocalDateTime;

public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String bio;
    private String avatarUrl;
    private LocalDateTime createdAt;

    private Boolean isFollowing;
    private Boolean isSelf;

    public UserDTO() {}

    public static UserDTOBuilder builder() {
        return new UserDTOBuilder();
    }

    public static class UserDTOBuilder {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private String bio;
        private String avatarUrl;
        private LocalDateTime createdAt;
        private Boolean isFollowing;
        private Boolean isSelf;

        public UserDTOBuilder id(Long id) { this.id = id; return this; }
        public UserDTOBuilder username(String username) { this.username = username; return this; }
        public UserDTOBuilder email(String email) { this.email = email; return this; }
        public UserDTOBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public UserDTOBuilder bio(String bio) { this.bio = bio; return this; }
        public UserDTOBuilder avatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; return this; }
        public UserDTOBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public UserDTOBuilder isFollowing(Boolean isFollowing) { this.isFollowing = isFollowing; return this; }
        public UserDTOBuilder isSelf(Boolean isSelf) { this.isSelf = isSelf; return this; }

        public UserDTO build() {
            UserDTO dto = new UserDTO();
            dto.id = this.id;
            dto.username = this.username;
            dto.email = this.email;
            dto.fullName = this.fullName;
            dto.bio = this.bio;
            dto.avatarUrl = this.avatarUrl;
            dto.createdAt = this.createdAt;
            dto.isFollowing = this.isFollowing;
            dto.isSelf = this.isSelf;
            return dto;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getIsFollowing() { return isFollowing; }
    public void setIsFollowing(Boolean isFollowing) { this.isFollowing = isFollowing; }

    public Boolean getIsSelf() { return isSelf; }
    public void setIsSelf(Boolean isSelf) { this.isSelf = isSelf; }
}
