package com.portfolio.backend.service;

import com.portfolio.backend.dto.CreatePostRequest;
import com.portfolio.backend.dto.PostDTO;
import com.portfolio.backend.entity.Post;
import com.portfolio.backend.entity.User;
import com.portfolio.backend.repository.CommentRepository;
import com.portfolio.backend.repository.PostLikeRepository;
import com.portfolio.backend.repository.PostRepository;
import com.portfolio.backend.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final UserService userService;

    public PostService(PostRepository postRepository,
                       UserRepository userRepository,
                       PostLikeRepository postLikeRepository,
                       CommentRepository commentRepository,
                       UserService userService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.postLikeRepository = postLikeRepository;
        this.commentRepository = commentRepository;
        this.userService = userService;
    }

    @Transactional
    @CacheEvict(value = {"postsFeed", "userPosts"}, allEntries = true)
    public PostDTO createPost(Long authorId, CreatePostRequest request) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = Post.builder()
                .author(author)
                .imageUrl(request.getImageUrl())
                .caption(request.getCaption())
                .build();

        postRepository.save(post);
        return mapToPostDTO(post, authorId);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "postsFeed", key = "#currentUserId + '-' + #page + '-' + #size")
    public Page<PostDTO> getFeedPosts(Long currentUserId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Post> posts = postRepository.findFeedPostsForUser(currentUserId, pageable);
        
        // Fallback to global community posts if current user has not followed anyone yet
        if (posts.isEmpty()) {
            posts = postRepository.findAll(pageable);
        }
        
        return posts.map(post -> mapToPostDTO(post, currentUserId));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "userPosts", key = "#username + '-' + #page + '-' + #size")
    public Page<PostDTO> getUserPosts(String username, Long currentUserId, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postRepository.findByAuthorIdOrderByCreatedAtDesc(user.getId(), pageable);
        return posts.map(post -> mapToPostDTO(post, currentUserId));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "postDetails", key = "#postId")
    public PostDTO getPostById(Long postId, Long currentUserId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        return mapToPostDTO(post, currentUserId);
    }

    @Transactional
    @CacheEvict(value = {"postsFeed", "userPosts", "postDetails"}, allEntries = true)
    public void deletePost(Long postId, Long currentUserId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!post.getAuthor().getId().equals(currentUserId)) {
            throw new RuntimeException("Unauthorized to delete this post");
        }

        postRepository.delete(post);
    }

    public PostDTO mapToPostDTO(Post post, Long currentUserId) {
        long likesCount = postLikeRepository.countByPostId(post.getId());
        long commentsCount = commentRepository.countByPostId(post.getId());
        boolean isLiked = currentUserId != null &&
                postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);

        return PostDTO.builder()
                .id(post.getId())
                .author(userService.mapToUserDTO(post.getAuthor()))
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .likesCount(likesCount)
                .commentsCount(commentsCount)
                .isLikedByCurrentUser(isLiked)
                .createdAt(post.getCreatedAt())
                .build();
    }
}
