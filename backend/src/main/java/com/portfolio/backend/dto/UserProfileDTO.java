package com.portfolio.backend.dto;

public class UserProfileDTO {
    private UserDTO user;
    private long postsCount;
    private long followersCount;
    private long followingCount;
    private boolean isFollowing;
    private boolean isSelf;

    public UserProfileDTO() {}

    public static UserProfileDTOBuilder builder() {
        return new UserProfileDTOBuilder();
    }

    public static class UserProfileDTOBuilder {
        private UserDTO user;
        private long postsCount;
        private long followersCount;
        private long followingCount;
        private boolean isFollowing;
        private boolean isSelf;

        public UserProfileDTOBuilder user(UserDTO user) { this.user = user; return this; }
        public UserProfileDTOBuilder postsCount(long postsCount) { this.postsCount = postsCount; return this; }
        public UserProfileDTOBuilder followersCount(long followersCount) { this.followersCount = followersCount; return this; }
        public UserProfileDTOBuilder followingCount(long followingCount) { this.followingCount = followingCount; return this; }
        public UserProfileDTOBuilder isFollowing(boolean isFollowing) { this.isFollowing = isFollowing; return this; }
        public UserProfileDTOBuilder isSelf(boolean isSelf) { this.isSelf = isSelf; return this; }

        public UserProfileDTO build() {
            UserProfileDTO dto = new UserProfileDTO();
            dto.user = this.user;
            dto.postsCount = this.postsCount;
            dto.followersCount = this.followersCount;
            dto.followingCount = this.followingCount;
            dto.isFollowing = this.isFollowing;
            dto.isSelf = this.isSelf;
            return dto;
        }
    }

    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }

    public long getPostsCount() { return postsCount; }
    public void setPostsCount(long postsCount) { this.postsCount = postsCount; }

    public long getFollowersCount() { return followersCount; }
    public void setFollowersCount(long followersCount) { this.followersCount = followersCount; }

    public long getFollowingCount() { return followingCount; }
    public void setFollowingCount(long followingCount) { this.followingCount = followingCount; }

    public boolean isFollowing() { return isFollowing; }
    public void setFollowing(boolean following) { isFollowing = following; }

    public boolean isSelf() { return isSelf; }
    public void setSelf(boolean self) { isSelf = self; }
}
