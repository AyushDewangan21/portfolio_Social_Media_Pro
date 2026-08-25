package com.portfolio.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class AddCommentRequest {
    @NotBlank(message = "Comment text cannot be empty")
    private String text;

    public AddCommentRequest() {}
    public AddCommentRequest(String text) {
        this.text = text;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
