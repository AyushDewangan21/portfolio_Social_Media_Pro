package com.portfolio.backend.dto;

import java.time.LocalDateTime;

public class CommentDTO {
    private Long id;
    private Long postId;
    private UserDTO author;
    private String text;
    private LocalDateTime createdAt;

    public CommentDTO() {}

    public static CommentDTOBuilder builder() {
        return new CommentDTOBuilder();
    }

    public static class CommentDTOBuilder {
        private Long id;
        private Long postId;
        private UserDTO author;
        private String text;
        private LocalDateTime createdAt;

        public CommentDTOBuilder id(Long id) { this.id = id; return this; }
        public CommentDTOBuilder postId(Long postId) { this.postId = postId; return this; }
        public CommentDTOBuilder author(UserDTO author) { this.author = author; return this; }
        public CommentDTOBuilder text(String text) { this.text = text; return this; }
        public CommentDTOBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public CommentDTO build() {
            CommentDTO dto = new CommentDTO();
            dto.id = this.id;
            dto.postId = this.postId;
            dto.author = this.author;
            dto.text = this.text;
            dto.createdAt = this.createdAt;
            return dto;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }

    public UserDTO getAuthor() { return author; }
    public void setAuthor(UserDTO author) { this.author = author; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
