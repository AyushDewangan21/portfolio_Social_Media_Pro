package com.portfolio.backend.service;

import com.portfolio.backend.dto.AuthDTO;
import com.portfolio.backend.dto.UserDTO;
import com.portfolio.backend.dto.UserProfileDTO;
import com.portfolio.backend.entity.User;
import com.portfolio.backend.repository.FollowRepository;
import com.portfolio.backend.repository.PostRepository;
import com.portfolio.backend.repository.UserRepository;
import com.portfolio.backend.security.JwtTokenProvider;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public UserService(UserRepository userRepository,
                       PostRepository postRepository,
                       FollowRepository followRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.followRepository = followRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName() != null ? request.getFullName() : request.getUsername())
                .bio(request.getBio())
                .avatarUrl("https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150")
                .build();

        userRepository.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);
        return new AuthDTO.AuthResponse(token, "Bearer", mapToUserDTO(user));
    }

    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);
        User user = userRepository.findByUsername(request.getUsernameOrEmail())
                .orElseGet(() -> userRepository.findByEmail(request.getUsernameOrEmail())
                        .orElseThrow(() -> new RuntimeException("User not found")));

        return new AuthDTO.AuthResponse(token, "Bearer", mapToUserDTO(user));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "userProfiles", key = "#username + '-' + (#currentUserId != null ? #currentUserId : 0)")
    public UserProfileDTO getUserProfile(String username, Long currentUserId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        long postsCount = postRepository.countByAuthorId(user.getId());
        long followersCount = followRepository.countByFollowingId(user.getId());
        long followingCount = followRepository.countByFollowerId(user.getId());

        boolean isFollowing = currentUserId != null &&
                followRepository.existsByFollowerIdAndFollowingId(currentUserId, user.getId());

        boolean isSelf = currentUserId != null && currentUserId.equals(user.getId());

        return UserProfileDTO.builder()
                .user(mapToUserDTO(user))
                .postsCount(postsCount)
                .followersCount(followersCount)
                .followingCount(followingCount)
                .isFollowing(isFollowing)
                .isSelf(isSelf)
                .build();
    }

    @CacheEvict(value = "userProfiles", allEntries = true)
    public UserDTO updateUserProfile(Long userId, String fullName, String bio, String avatarUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (fullName != null) user.setFullName(fullName);
        if (bio != null) user.setBio(bio);
        if (avatarUrl != null) user.setAvatarUrl(avatarUrl);

        userRepository.save(user);
        return mapToUserDTO(user);
    }

    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers(Long currentUserId) {
        List<User> users = userRepository.findAll();
        return users.stream().map(user -> {
            UserDTO dto = mapToUserDTO(user);
            boolean isSelf = currentUserId != null && currentUserId.equals(user.getId());
            boolean isFollowing = currentUserId != null && !isSelf &&
                    followRepository.existsByFollowerIdAndFollowingId(currentUserId, user.getId());
            dto.setIsSelf(isSelf);
            dto.setIsFollowing(isFollowing);
            return dto;
        }).collect(Collectors.toList());
    }

    public UserDTO mapToUserDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .bio(user.getBio())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
