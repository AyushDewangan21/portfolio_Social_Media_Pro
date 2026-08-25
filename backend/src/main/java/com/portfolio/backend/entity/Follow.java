package com.portfolio.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "follows",
    uniqueConstraints = @UniqueConstraint(columnNames = {"follower_id", "following_id"})
)
public class Follow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "follower_id", nullable = false)
    private User follower;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "following_id", nullable = false)
    private User following;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public Follow() {}

    public static FollowBuilder builder() {
        return new FollowBuilder();
    }

    public static class FollowBuilder {
        private Long id;
        private User follower;
        private User following;

        public FollowBuilder id(Long id) { this.id = id; return this; }
        public FollowBuilder follower(User follower) { this.follower = follower; return this; }
        public FollowBuilder following(User following) { this.following = following; return this; }

        public Follow build() {
            Follow f = new Follow();
            f.id = this.id;
            f.follower = this.follower;
            f.following = this.following;
            return f;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getFollower() { return follower; }
    public void setFollower(User follower) { this.follower = follower; }

    public User getFollowing() { return following; }
    public void setFollowing(User following) { this.following = following; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
