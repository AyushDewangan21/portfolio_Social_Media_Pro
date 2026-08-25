package com.portfolio.backend.controller;

import com.portfolio.backend.dto.CreatePostRequest;
import com.portfolio.backend.dto.PostDTO;
import com.portfolio.backend.security.UserPrincipal;
import com.portfolio.backend.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostDTO> createPost(@Valid @RequestBody CreatePostRequest request,
                                               @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(postService.createPost(currentUser.getId(), request));
    }

    @GetMapping("/feed")
    public ResponseEntity<Page<PostDTO>> getFeedPosts(@AuthenticationPrincipal UserPrincipal currentUser,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(postService.getFeedPosts(currentUser.getId(), page, size));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<Page<PostDTO>> getUserPosts(@PathVariable String username,
                                                      @AuthenticationPrincipal UserPrincipal currentUser,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "12") int size) {
        Long currentUserId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(postService.getUserPosts(username, currentUserId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getPostById(@PathVariable Long id,
                                               @AuthenticationPrincipal UserPrincipal currentUser) {
        Long currentUserId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(postService.getPostById(id, currentUserId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id,
                                           @AuthenticationPrincipal UserPrincipal currentUser) {
        postService.deletePost(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
