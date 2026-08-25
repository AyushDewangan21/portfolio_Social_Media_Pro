import { useState, useEffect } from 'react';
import { apiFetch } from '../services/api';
import { PostCard } from '../components/PostCard';
import { Loader } from '../components/Loader';

export const FeedPage = ({ onSelectUser, onOpenCreatePost }) => {
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [fetchingMore, setFetchingMore] = useState(false);

  const fetchFeed = async (pageNum = 0, isAppend = false) => {
    try {
      if (isAppend) setFetchingMore(true);
      else setLoading(true);

      const res = await apiFetch(`/posts/feed?page=${pageNum}&size=5`);
      const newPosts = res.content || [];

      if (isAppend) {
        setPosts((prev) => [...prev, ...newPosts]);
      } else {
        setPosts(newPosts);
      }
      setTotalPages(res.totalPages || 1);
    } catch (err) {
      console.error('Failed to fetch feed:', err);
    } finally {
      setLoading(false);
      setFetchingMore(false);
    }
  };

  useEffect(() => {
    fetchFeed(0, false);
  }, []);

  const handleLoadMore = () => {
    if (page + 1 < totalPages) {
      const nextPage = page + 1;
      setPage(nextPage);
      fetchFeed(nextPage, true);
    }
  };

  const stories = [
    { username: 'alex', name: 'Alex', img: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150' },
    { username: 'sarah', name: 'Sarah', img: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150' },
    { username: 'david', name: 'David', img: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150' },
    { username: 'elena', name: 'Elena', img: 'https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150' },
    { username: 'marcus', name: 'Marcus', img: 'https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150' },
  ];

  return (
    <div className="max-w-xl mx-auto py-6 px-4">
      {/* Instagram Story Bar */}
      <div className="bg-[#111726]/60 backdrop-blur-md border border-gray-800/80 rounded-2xl p-4 mb-6 flex gap-4 overflow-x-auto scrollbar-none">
        <div 
          onClick={onOpenCreatePost}
          className="flex flex-col items-center cursor-pointer min-w-[64px] group"
        >
          <div className="w-14 h-14 rounded-full border-2 border-dashed border-indigo-500/60 p-0.5 flex items-center justify-center bg-gray-900 group-hover:scale-105 transition-transform">
            <span className="text-xl">➕</span>
          </div>
          <span className="text-[11px] text-gray-300 font-medium mt-1 truncate">Your Story</span>
        </div>

        {stories.map((s, idx) => (
          <div 
            key={idx}
            onClick={() => onSelectUser(s.username)}
            className="flex flex-col items-center cursor-pointer min-w-[64px] group"
          >
            <div className="w-14 h-14 rounded-full bg-gradient-to-tr from-amber-400 via-pink-500 to-indigo-600 p-[2px] shadow-md group-hover:scale-105 transition-transform">
              <img
                src={s.img}
                alt={s.username}
                className="w-full h-full rounded-full object-cover border-2 border-[#111726]"
              />
            </div>
            <span className="text-[11px] text-gray-300 font-medium mt-1 truncate max-w-[64px]">{s.name}</span>
          </div>
        ))}
      </div>

      {/* Main Posts Feed */}
      {loading ? (
        <Loader size="lg" />
      ) : posts.length === 0 ? (
        <div className="text-center py-12 bg-gray-900/40 border border-gray-800 rounded-2xl p-8">
          <span className="text-4xl block mb-3">📷</span>
          <h3 className="font-bold text-lg text-gray-200">No Posts in Feed</h3>
          <p className="text-sm text-gray-400 mt-1 mb-4">Be the first to share a moment or follow creators!</p>
          <button
            onClick={onOpenCreatePost}
            className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white font-bold text-xs rounded-xl shadow-lg shadow-indigo-500/20 cursor-pointer"
          >
            Create First Post
          </button>
        </div>
      ) : (
        <div>
          {posts.map((post) => (
            <PostCard
              key={post.id}
              post={post}
              onSelectUser={onSelectUser}
            />
          ))}

          {page + 1 < totalPages && (
            <div className="text-center py-4">
              <button
                onClick={handleLoadMore}
                disabled={fetchingMore}
                className="px-6 py-2.5 bg-gray-800 hover:bg-gray-700 text-gray-200 font-semibold text-xs rounded-xl border border-gray-700 cursor-pointer"
              >
                {fetchingMore ? 'Loading more...' : 'Load More Posts'}
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
