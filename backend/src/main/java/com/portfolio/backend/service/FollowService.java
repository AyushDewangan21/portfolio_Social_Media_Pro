package com.portfolio.backend.service;

import com.portfolio.backend.dto.UserDTO;
import com.portfolio.backend.entity.Follow;
import com.portfolio.backend.entity.User;
import com.portfolio.backend.repository.FollowRepository;
import com.portfolio.backend.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public FollowService(FollowRepository followRepository, UserRepository userRepository, UserService userService) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Transactional
    @CacheEvict(value = {"userProfiles", "postsFeed"}, allEntries = true)
    public Map<String, Object> toggleFollow(Long followerId, Long targetUserId) {
        if (followerId.equals(targetUserId)) {
            throw new RuntimeException("You cannot follow yourself!");
        }

        User follower = userRepository.findById(followerId)
                .orElseThrow(() -> new RuntimeException("Follower not found"));
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("Target user not found"));

        boolean isFollowing = followRepository.existsByFollowerIdAndFollowingId(followerId, targetUserId);

        if (isFollowing) {
            followRepository.deleteByFollowerIdAndFollowingId(followerId, targetUserId);
            long followerCount = followRepository.countByFollowingId(targetUserId);
            return Map.of("isFollowing", false, "followersCount", followerCount);
        } else {
            Follow follow = Follow.builder()
                    .follower(follower)
                    .following(targetUser)
                    .build();
            followRepository.save(follow);
            long followerCount = followRepository.countByFollowingId(targetUserId);
            return Map.of("isFollowing", true, "followersCount", followerCount);
        }
    }

    @Transactional(readOnly = true)
    public List<UserDTO> getFollowers(Long userId) {
        return followRepository.findFollowerUsersByFollowingId(userId).stream()
                .map(userService::mapToUserDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserDTO> getFollowing(Long userId) {
        return followRepository.findFollowingUsersByFollowerId(userId).stream()
                .map(userService::mapToUserDTO)
                .collect(Collectors.toList());
    }
}
