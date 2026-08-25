package com.portfolio.backend.repository;

import com.portfolio.backend.entity.Follow;
import com.portfolio.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    Optional<Follow> findByFollowerIdAndFollowingId(Long followerId, Long followingId);
    Boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);
    Long countByFollowerId(Long followerId);
    Long countByFollowingId(Long followingId);
    void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);

    @Query("SELECT f.following FROM Follow f WHERE f.follower.id = :followerId")
    List<User> findFollowingUsersByFollowerId(@Param("followerId") Long followerId);

    @Query("SELECT f.follower FROM Follow f WHERE f.following.id = :followingId")
    List<User> findFollowerUsersByFollowingId(@Param("followingId") Long followingId);
}
