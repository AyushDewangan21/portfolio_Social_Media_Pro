import { useState, useEffect } from 'react';
import { apiFetch } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Loader } from '../components/Loader';

export const ProfilePage = ({ username, onSelectUser, onOpenFollowers }) => {
  const { user: currentUser } = useAuth();
  const targetUsername = username || currentUser?.username;

  const [profile, setProfile] = useState(null);
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [following, setFollowing] = useState(false);
  const [followersCount, setFollowersCount] = useState(0);

  const fetchProfileData = async () => {
    try {
      setLoading(true);
      const profileData = await apiFetch(`/users/${targetUsername}`);
      setProfile(profileData);
      setFollowing(profileData.isFollowing);
      setFollowersCount(profileData.followersCount);

      const postsData = await apiFetch(`/posts/user/${targetUsername}`);
      setPosts(postsData.content || []);
    } catch (err) {
      console.error('Failed to load profile:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchProfileData();
  }, [targetUsername]);

  const handleToggleFollow = async () => {
    try {
      const res = await apiFetch(`/users/${profile.user.id}/follow`, { method: 'POST' });
      setFollowing(res.isFollowing);
      setFollowersCount(res.followersCount);
    } catch (err) {
      console.error('Failed to toggle follow:', err);
    }
  };

  if (loading) return <Loader size="lg" />;
  if (!profile) return <div className="text-center py-12 text-gray-400">User profile not found.</div>;

  const user = profile.user;

  return (
    <div className="max-w-3xl mx-auto py-8 px-4">
      {/* Header Profile Section */}
      <div className="bg-[#111726]/80 backdrop-blur-md border border-gray-800 rounded-3xl p-6 sm:p-8 mb-8 shadow-2xl">
        <div className="flex flex-col sm:flex-row items-center sm:items-start gap-6 sm:gap-8">
          <img
            src={user.avatarUrl || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150'}
            alt={user.username}
            className="w-24 h-24 sm:w-28 sm:h-28 rounded-full object-cover ring-4 ring-indigo-500/30 shadow-xl"
          />

          <div className="flex-1 text-center sm:text-left">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-4">
              <div>
                <h2 className="text-2xl font-black text-white">{user.fullName || user.username}</h2>
                <p className="text-sm font-mono text-indigo-400">@{user.username}</p>
              </div>

              {!profile.isSelf && (
                <button
                  onClick={handleToggleFollow}
                  className={`px-6 py-2.5 rounded-xl font-bold text-xs shadow-lg transition-all cursor-pointer ${
                    following
                      ? 'bg-gray-800 hover:bg-red-500/20 text-gray-200 hover:text-red-400 border border-gray-700'
                      : 'bg-indigo-600 hover:bg-indigo-500 text-white shadow-indigo-500/25'
                  }`}
                >
                  {following ? 'Following' : 'Follow User'}
                </button>
              )}
            </div>

            {user.bio && (
              <p className="text-sm text-gray-300 leading-relaxed mb-6 max-w-lg">
                {user.bio}
              </p>
            )}

            {/* Stats Bar */}
            <div className="flex justify-center sm:justify-start gap-8 pt-4 border-t border-gray-800/80">
              <div className="text-center sm:text-left">
                <span className="block font-black text-xl text-white">{profile.postsCount}</span>
                <span className="text-xs text-gray-400 font-semibold uppercase tracking-wider">Posts</span>
              </div>

              <div 
                onClick={() => onOpenFollowers(user.id, 'followers')}
                className="text-center sm:text-left cursor-pointer group"
              >
                <span className="block font-black text-xl text-white group-hover:text-indigo-400 transition-colors">{followersCount}</span>
                <span className="text-xs text-gray-400 font-semibold uppercase tracking-wider group-hover:text-indigo-300 transition-colors">Followers</span>
              </div>

              <div 
                onClick={() => onOpenFollowers(user.id, 'following')}
                className="text-center sm:text-left cursor-pointer group"
              >
                <span className="block font-black text-xl text-white group-hover:text-indigo-400 transition-colors">{profile.followingCount}</span>
                <span className="text-xs text-gray-400 font-semibold uppercase tracking-wider group-hover:text-indigo-300 transition-colors">Following</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Grid of Posts */}
      <h3 className="text-lg font-bold text-gray-200 mb-4 flex items-center gap-2">
        <span>🖼️</span> Posts Grid ({posts.length})
      </h3>

      {posts.length === 0 ? (
        <div className="text-center py-12 bg-gray-900/40 border border-gray-800 rounded-2xl p-6 text-gray-400 text-sm">
          No posts uploaded yet.
        </div>
      ) : (
        <div className="grid grid-cols-2 sm:grid-cols-3 gap-4">
          {posts.map((post) => (
            <div key={post.id} className="relative aspect-square bg-gray-900 rounded-xl overflow-hidden group shadow-lg">
              <img
                src={post.imageUrl}
                alt={post.caption || 'Post image'}
                className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
              />
              <div className="absolute inset-0 bg-black/60 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-4 text-white font-bold text-sm">
                <span>❤️ {post.likesCount}</span>
                <span>💬 {post.commentsCount}</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
