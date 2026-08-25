import { useState } from 'react';
import { apiFetch } from '../services/api';

export const PostCard = ({ post, onPostDeleted, onSelectUser }) => {
  const [liked, setLiked] = useState(post.isLikedByCurrentUser);
  const [likesCount, setLikesCount] = useState(post.likesCount || 0);
  const [commentsCount, setCommentsCount] = useState(post.commentsCount || 0);
  const [showComments, setShowComments] = useState(false);
  const [comments, setComments] = useState([]);
  const [commentText, setCommentText] = useState('');
  const [loadingComments, setLoadingComments] = useState(false);
  const [submittingComment, setSubmittingComment] = useState(false);

  const handleToggleLike = async () => {
    const prevLiked = liked;
    const prevCount = likesCount;

    // Optimistic UI update
    setLiked(!prevLiked);
    setLikesCount(prevLiked ? prevCount - 1 : prevCount + 1);

    try {
      const res = await apiFetch(`/posts/${post.id}/likes`, { method: 'POST' });
      setLiked(res.isLiked);
      setLikesCount(res.likesCount);
    } catch (err) {
      setLiked(prevLiked);
      setLikesCount(prevCount);
    }
  };

  const loadComments = async () => {
    if (!showComments) {
      setLoadingComments(true);
      try {
        const res = await apiFetch(`/posts/${post.id}/comments`);
        setComments(res.content || []);
      } catch (err) {
        console.error('Failed to load comments:', err);
      } finally {
        setLoadingComments(false);
      }
    }
    setShowComments(!showComments);
  };

  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!commentText.trim()) return;

    setSubmittingComment(true);
    try {
      const newComment = await apiFetch(`/posts/${post.id}/comments`, {
        method: 'POST',
        body: JSON.stringify({ text: commentText.trim() }),
      });
      setComments((prev) => [newComment, ...prev]);
      setCommentsCount((prev) => prev + 1);
      setCommentText('');
    } catch (err) {
      console.error('Failed to post comment:', err);
    } finally {
      setSubmittingComment(false);
    }
  };

  return (
    <article className="bg-[#111726]/80 backdrop-blur-md border border-gray-800/80 rounded-2xl overflow-hidden shadow-xl hover:border-gray-700/80 transition-all mb-6">
      {/* Header */}
      <div className="flex items-center justify-between p-4 border-b border-gray-800/40">
        <div 
          onClick={() => onSelectUser(post.author?.username)}
          className="flex items-center gap-3 cursor-pointer group"
        >
          <img
            src={post.author?.avatarUrl || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150'}
            alt={post.author?.username}
            className="w-10 h-10 rounded-full object-cover ring-2 ring-indigo-500/30 group-hover:ring-indigo-400 transition-all"
          />
          <div>
            <h4 className="font-bold text-sm text-gray-100 group-hover:text-indigo-400 transition-colors">
              {post.author?.fullName || post.author?.username}
            </h4>
            <p className="text-xs text-gray-400">@{post.author?.username}</p>
          </div>
        </div>

        <span className="text-xs text-gray-500 font-mono">
          {new Date(post.createdAt).toLocaleDateString()}
        </span>
      </div>

      {/* Post Image */}
      <div className="relative bg-black/40 aspect-square sm:aspect-[4/3] flex items-center justify-center overflow-hidden">
        <img
          src={post.imageUrl}
          alt="Post content"
          className="w-full h-full object-cover"
        />
      </div>

      {/* Action Bar */}
      <div className="p-4">
        <div className="flex items-center gap-4 mb-3">
          <button
            onClick={handleToggleLike}
            className={`flex items-center gap-1.5 text-sm font-semibold transition-all cursor-pointer ${
              liked ? 'text-rose-500 scale-105' : 'text-gray-400 hover:text-rose-400'
            }`}
          >
            <span className="text-xl">{liked ? '❤️' : '🤍'}</span>
            <span>{likesCount}</span>
          </button>

          <button
            onClick={loadComments}
            className="flex items-center gap-1.5 text-sm font-semibold text-gray-400 hover:text-indigo-400 transition-all cursor-pointer"
          >
            <span className="text-xl">💬</span>
            <span>{commentsCount}</span>
          </button>
        </div>

        {/* Caption */}
        {post.caption && (
          <p className="text-sm text-gray-200 leading-relaxed mb-3">
            <span 
              onClick={() => onSelectUser(post.author?.username)}
              className="font-bold text-gray-100 mr-2 cursor-pointer hover:underline"
            >
              @{post.author?.username}
            </span>
            {post.caption}
          </p>
        )}

        {/* Comments Drawer */}
        {showComments && (
          <div className="mt-4 pt-3 border-t border-gray-800/60">
            <form onSubmit={handleAddComment} className="flex gap-2 mb-4">
              <input
                type="text"
                placeholder="Add a comment..."
                value={commentText}
                onChange={(e) => setCommentText(e.target.value)}
                className="flex-1 bg-gray-900/90 border border-gray-800 rounded-xl px-3.5 py-2 text-sm text-gray-100 placeholder-gray-500 focus:outline-none focus:border-indigo-500/60"
              />
              <button
                type="submit"
                disabled={submittingComment || !commentText.trim()}
                className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-40 text-white font-semibold text-xs rounded-xl transition-all cursor-pointer"
              >
                Post
              </button>
            </form>

            {loadingComments ? (
              <p className="text-xs text-gray-500 text-center py-2">Loading comments...</p>
            ) : comments.length === 0 ? (
              <p className="text-xs text-gray-500 text-center py-2">No comments yet. Be the first!</p>
            ) : (
              <div className="space-y-2.5 max-h-48 overflow-y-auto pr-1">
                {comments.map((c) => (
                  <div key={c.id} className="text-xs bg-gray-900/50 p-2.5 rounded-lg border border-gray-800/40">
                    <span 
                      onClick={() => onSelectUser(c.author?.username)}
                      className="font-bold text-indigo-300 mr-2 cursor-pointer hover:underline"
                    >
                      @{c.author?.username}
                    </span>
                    <span className="text-gray-300">{c.text}</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    </article>
  );
};
