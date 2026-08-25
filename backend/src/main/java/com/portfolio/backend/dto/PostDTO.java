package com.portfolio.backend.dto;

import java.time.LocalDateTime;

public class PostDTO {
    private Long id;
    private UserDTO author;
    private String imageUrl;
    private String caption;
    private long likesCount;
    private long commentsCount;
    private boolean isLikedByCurrentUser;
    private LocalDateTime createdAt;

    public PostDTO() {}

    public static PostDTOBuilder builder() {
        return new PostDTOBuilder();
    }

    public static class PostDTOBuilder {
        private Long id;
        private UserDTO author;
        private String imageUrl;
        private String caption;
        private long likesCount;
        private long commentsCount;
        private boolean isLikedByCurrentUser;
        private LocalDateTime createdAt;

        public PostDTOBuilder id(Long id) { this.id = id; return this; }
        public PostDTOBuilder author(UserDTO author) { this.author = author; return this; }
        public PostDTOBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
        public PostDTOBuilder caption(String caption) { this.caption = caption; return this; }
        public PostDTOBuilder likesCount(long likesCount) { this.likesCount = likesCount; return this; }
        public PostDTOBuilder commentsCount(long commentsCount) { this.commentsCount = commentsCount; return this; }
        public PostDTOBuilder isLikedByCurrentUser(boolean isLikedByCurrentUser) { this.isLikedByCurrentUser = isLikedByCurrentUser; return this; }
        public PostDTOBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public PostDTO build() {
            PostDTO dto = new PostDTO();
            dto.id = this.id;
            dto.author = this.author;
            dto.imageUrl = this.imageUrl;
            dto.caption = this.caption;
            dto.likesCount = this.likesCount;
            dto.commentsCount = this.commentsCount;
            dto.isLikedByCurrentUser = this.isLikedByCurrentUser;
            dto.createdAt = this.createdAt;
            return dto;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserDTO getAuthor() { return author; }
    public void setAuthor(UserDTO author) { this.author = author; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public long getLikesCount() { return likesCount; }
    public void setLikesCount(long likesCount) { this.likesCount = likesCount; }

    public long getCommentsCount() { return commentsCount; }
    public void setCommentsCount(long commentsCount) { this.commentsCount = commentsCount; }

    public boolean isLikedByCurrentUser() { return isLikedByCurrentUser; }
    public void setLikedByCurrentUser(boolean likedByCurrentUser) { isLikedByCurrentUser = likedByCurrentUser; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
