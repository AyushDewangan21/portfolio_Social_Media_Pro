package com.portfolio.backend.service;

import com.portfolio.backend.dto.AddCommentRequest;
import com.portfolio.backend.dto.CommentDTO;
import com.portfolio.backend.entity.Comment;
import com.portfolio.backend.entity.Post;
import com.portfolio.backend.entity.PostLike;
import com.portfolio.backend.entity.User;
import com.portfolio.backend.repository.CommentRepository;
import com.portfolio.backend.repository.PostLikeRepository;
import com.portfolio.backend.repository.PostRepository;
import com.portfolio.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class InteractionService {

    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public InteractionService(PostLikeRepository postLikeRepository,
                              CommentRepository commentRepository,
                              PostRepository postRepository,
                              UserRepository userRepository,
                              UserService userService) {
        this.postLikeRepository = postLikeRepository;
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Transactional
    public Map<String, Object> toggleLike(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isLiked = postLikeRepository.existsByPostIdAndUserId(postId, userId);

        if (isLiked) {
            postLikeRepository.deleteByPostIdAndUserId(postId, userId);
            long likesCount = postLikeRepository.countByPostId(postId);
            return Map.of("isLiked", false, "likesCount", likesCount);
        } else {
            PostLike like = PostLike.builder()
                    .post(post)
                    .user(user)
                    .build();
            postLikeRepository.save(like);
            long likesCount = postLikeRepository.countByPostId(postId);
            return Map.of("isLiked", true, "likesCount", likesCount);
        }
    }

    @Transactional
    public CommentDTO addComment(Long postId, Long userId, AddCommentRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = Comment.builder()
                .post(post)
                .author(user)
                .text(request.getText())
                .build();

        commentRepository.save(comment);

        return CommentDTO.builder()
                .id(comment.getId())
                .postId(postId)
                .author(userService.mapToUserDTO(user))
                .text(comment.getText())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public Page<CommentDTO> getPostComments(Long postId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable);
        return comments.map(c -> CommentDTO.builder()
                .id(c.getId())
                .postId(postId)
                .author(userService.mapToUserDTO(c.getAuthor()))
                .text(c.getText())
                .createdAt(c.getCreatedAt())
                .build());
    }
}
