package com.portfolio.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class CreatePostRequest {
    @NotBlank(message = "Image URL or media path is required")
    private String imageUrl;
    private String caption;

    public CreatePostRequest() {}
    public CreatePostRequest(String imageUrl, String caption) {
        this.imageUrl = imageUrl;
        this.caption = caption;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
}
