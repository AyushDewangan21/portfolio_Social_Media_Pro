package com.portfolio.backend.controller;

import com.portfolio.backend.dto.AddCommentRequest;
import com.portfolio.backend.dto.CommentDTO;
import com.portfolio.backend.security.UserPrincipal;
import com.portfolio.backend.service.InteractionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/{postId}/likes")
    public ResponseEntity<Map<String, Object>> toggleLike(@PathVariable Long postId,
                                                         @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(interactionService.toggleLike(postId, currentUser.getId()));
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentDTO> addComment(@PathVariable Long postId,
                                                @Valid @RequestBody AddCommentRequest request,
                                                @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(interactionService.addComment(postId, currentUser.getId(), request));
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<Page<CommentDTO>> getComments(@PathVariable Long postId,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(interactionService.getPostComments(postId, page, size));
    }
}
