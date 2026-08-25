package com.portfolio.backend.config;

import com.portfolio.backend.entity.Comment;
import com.portfolio.backend.entity.Follow;
import com.portfolio.backend.entity.Post;
import com.portfolio.backend.entity.PostLike;
import com.portfolio.backend.entity.User;
import com.portfolio.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final FollowRepository followRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PostRepository postRepository,
                           PostLikeRepository postLikeRepository,
                           CommentRepository commentRepository,
                           FollowRepository followRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.postLikeRepository = postLikeRepository;
        this.commentRepository = commentRepository;
        this.followRepository = followRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (postRepository.count() > 0) {
            System.out.println(">>> Database already initialized with posts. Skipping dummy data seed.");
            return;
        }

        System.out.println(">>> Seeding 10 Dummy Users, Posts, Likes, Comments, and Follows...");

        String defaultPassword = passwordEncoder.encode("password123");

        // 1. Create or load Users
        List<User> users = userRepository.findAll();
        if (users.size() < 10) {
            List<User> newUsers = new ArrayList<>();
            newUsers.add(User.builder().username("alex_j").email("alex@example.com").password(defaultPassword).fullName("Alex Johnson").bio("Fullstack engineer & coffee enthusiast ☕").avatarUrl("https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200").build());
            newUsers.add(User.builder().username("sarah_dev").email("sarah@example.com").password(defaultPassword).fullName("Sarah Miller").bio("UI/UX Designer & React developer ✨").avatarUrl("https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200").build());
            newUsers.add(User.builder().username("david_t").email("david@example.com").password(defaultPassword).fullName("David Taylor").bio("Spring Boot & Cloud Architect ☁️").avatarUrl("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200").build());
            newUsers.add(User.builder().username("elena_d").email("elena@example.com").password(defaultPassword).fullName("Elena Rostova").bio("Digital Artist & Creative Coder 🎨").avatarUrl("https://images.unsplash.com/photo-1517841905240-472988babdf9?w=200").build());
            newUsers.add(User.builder().username("marcus_c").email("marcus@example.com").password(defaultPassword).fullName("Marcus Chen").bio("Cybersecurity researcher & Linux fan 🐧").avatarUrl("https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=200").build());
            newUsers.add(User.builder().username("lisa_photo").email("lisa@example.com").password(defaultPassword).fullName("Lisa Anderson").bio("Travel & Street Photographer 📷").avatarUrl("https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=200").build());
            newUsers.add(User.builder().username("ryan_fit").email("ryan@example.com").password(defaultPassword).fullName("Ryan Cooper").bio("Fitness trainer & Wellness coach 🏋️").avatarUrl("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200").build());
            newUsers.add(User.builder().username("emma_w").email("emma@example.com").password(defaultPassword).fullName("Emma Watson").bio("Wanderlust adventurer & nature lover 🌿").avatarUrl("https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=200").build());
            newUsers.add(User.builder().username("jordan_m").email("jordan@example.com").password(defaultPassword).fullName("Jordan Blake").bio("Music producer & Synth enthusiast 🎹").avatarUrl("https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=200").build());
            newUsers.add(User.builder().username("sophia_art").email("sophia@example.com").password(defaultPassword).fullName("Sophia Martinez").bio("3D Motion Designer & Visual Artist 💫").avatarUrl("https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200").build());

            for (User u : newUsers) {
                if (!userRepository.existsByUsername(u.getUsername()) && !userRepository.existsByEmail(u.getEmail())) {
                    userRepository.save(u);
                }
            }
            users = userRepository.findAll();
        }

        // 2. Create Follow Relationships
        if (followRepository.count() == 0 && users.size() >= 2) {
            for (int i = 0; i < users.size(); i++) {
                User follower = users.get(i);
                User following = users.get((i + 1) % users.size());
                User following2 = users.get((i + 3) % users.size());
                if (!followRepository.existsByFollowerIdAndFollowingId(follower.getId(), following.getId())) {
                    followRepository.save(Follow.builder().follower(follower).following(following).build());
                }
                if (!followRepository.existsByFollowerIdAndFollowingId(follower.getId(), following2.getId())) {
                    followRepository.save(Follow.builder().follower(follower).following(following2).build());
                }
            }
        }

        // 3. Create 10 Posts
        List<Post> posts = new ArrayList<>();
        posts.add(Post.builder().author(users.get(0)).imageUrl("https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800").caption("Exploring abstract digital geometry & dark aesthetics 🌌 #digitalart #design").build());
        posts.add(Post.builder().author(users.get(1)).imageUrl("https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?w=800").caption("Working on a brand new React & Tailwind UI design system! 🚀 #frontend #webdev").build());
        posts.add(Post.builder().author(users.get(2)).imageUrl("https://images.unsplash.com/photo-1518791841217-8f162f1e1131?w=800").caption("Morning coffee and microservices architecture design ☕💻 #springboot #backend").build());
        posts.add(Post.builder().author(users.get(3)).imageUrl("https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800").caption("Sunset reflections over the ocean. Nature never fails to inspire 🌊✨").build());
        posts.add(Post.builder().author(users.get(4)).imageUrl("https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=800").caption("Cybersecurity lab setup ready for testing! 🔒🛡️ #security #code").build());
        posts.add(Post.builder().author(users.get(5)).imageUrl("https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=800").caption("Foggy morning mountain views. Breathing fresh air 🏔️📷").build());
        posts.add(Post.builder().author(users.get(6)).imageUrl("https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=800").caption("Consistency is key! Early morning workout done 💪🔥 #fitness").build());
        posts.add(Post.builder().author(users.get(7)).imageUrl("https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=800").caption("Road trip through the serene lakes and pine trees 🌲🚗").build());
        posts.add(Post.builder().author(users.get(8)).imageUrl("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=800").caption("Late night studio session creating new ambient beats 🎧🎶").build());
        posts.add(Post.builder().author(users.get(9 % users.size())).imageUrl("https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=800").caption("Vibrant fluid color gradient experiments 🌈🎨").build());

        postRepository.saveAll(posts);

        // 4. Create Likes & Comments
        for (int i = 0; i < posts.size(); i++) {
            Post post = posts.get(i);
            User liker1 = users.get((i + 1) % users.size());
            User liker2 = users.get((i + 2) % users.size());

            postLikeRepository.save(PostLike.builder().post(post).user(liker1).build());
            postLikeRepository.save(PostLike.builder().post(post).user(liker2).build());

            commentRepository.save(Comment.builder().post(post).author(liker1).text("This looks absolutely amazing! 🔥").build());
            commentRepository.save(Comment.builder().post(post).author(liker2).text("Great shot! Thanks for sharing 🙌").build());
        }

        System.out.println(">>> Dummy Data Successfully Injected: 10 Users, Posts, Likes, Comments, and Follows!");
    }
}
