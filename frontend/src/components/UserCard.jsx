import { useState } from 'react';
import { apiFetch } from '../services/api';

export const UserCard = ({ user, initialFollowing, onSelectUser }) => {
  const [following, setFollowing] = useState(
    initialFollowing !== undefined ? initialFollowing : (user?.isFollowing || false)
  );
  const [loading, setLoading] = useState(false);

  const handleToggleFollow = async (e) => {
    e.stopPropagation();
    setLoading(true);
    try {
      const res = await apiFetch(`/users/${user.id}/follow`, { method: 'POST' });
      setFollowing(res.isFollowing);
    } catch (err) {
      console.error('Failed to toggle follow:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div 
      onClick={() => onSelectUser(user.username)}
      className="flex items-center justify-between p-4 bg-gray-900/60 border border-gray-800 rounded-xl hover:border-indigo-500/40 transition-all cursor-pointer group"
    >
      <div className="flex items-center gap-3">
        <img
          src={user.avatarUrl || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150'}
          alt={user.username}
          className="w-12 h-12 rounded-full object-cover ring-2 ring-indigo-500/30 group-hover:ring-indigo-400 transition-all"
        />
        <div>
          <div className="flex items-center gap-1.5">
            <h4 className="font-bold text-sm text-gray-100 group-hover:text-indigo-400 transition-colors">
              {user.fullName || user.username}
            </h4>
            {user.isSelf && (
              <span className="text-[10px] bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 px-1.5 py-0.5 rounded font-semibold">
                You
              </span>
            )}
          </div>
          <p className="text-xs text-gray-400">@{user.username}</p>
          {user.bio && <p className="text-xs text-gray-500 mt-1 line-clamp-1">{user.bio}</p>}
        </div>
      </div>

      {!user.isSelf && (
        <button
          onClick={handleToggleFollow}
          disabled={loading}
          className={`px-3.5 py-1.5 rounded-lg text-xs font-bold transition-all cursor-pointer ${
            following
              ? 'bg-gray-800 hover:bg-red-500/20 text-gray-300 hover:text-red-400 border border-gray-700'
              : 'bg-indigo-600 hover:bg-indigo-500 text-white shadow-md shadow-indigo-500/20'
          }`}
        >
          {loading ? '...' : following ? 'Following' : 'Follow'}
        </button>
      )}
    </div>
  );
};
