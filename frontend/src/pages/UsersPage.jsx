import { useState, useEffect } from 'react';
import { apiFetch } from '../services/api';
import { UserCard } from '../components/UserCard';
import { Loader } from '../components/Loader';

export const UsersPage = ({ onSelectUser }) => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');

  const fetchAllUsers = async () => {
    try {
      setLoading(true);
      const data = await apiFetch('/users');
      setUsers(data || []);
    } catch (err) {
      console.error('Failed to fetch users:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAllUsers();
  }, []);

  const filteredUsers = users.filter((u) => {
    const query = searchQuery.toLowerCase();
    return (
      u.username?.toLowerCase().includes(query) ||
      u.fullName?.toLowerCase().includes(query) ||
      u.bio?.toLowerCase().includes(query)
    );
  });

  return (
    <div className="max-w-2xl mx-auto py-8 px-4">
      {/* Header */}
      <div className="mb-6">
        <h1 className="text-2xl font-black bg-gradient-to-r from-indigo-400 via-purple-300 to-pink-400 bg-clip-text text-transparent">
          Explore All Users
        </h1>
        <p className="text-sm text-gray-400 mt-1">
          Discover members of the community, view their profiles, and follow them.
        </p>
      </div>

      {/* Search Bar */}
      <div className="relative mb-6">
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          placeholder="Search by name, username, or bio..."
          className="w-full bg-gray-900/90 border border-gray-800 rounded-xl px-4 py-3 pl-10 text-sm text-gray-100 placeholder-gray-500 focus:outline-none focus:border-indigo-500/60 focus:ring-1 focus:ring-indigo-500/60 transition-all"
        />
        <span className="absolute left-3.5 top-3.5 text-gray-500 text-sm">🔍</span>
        {searchQuery && (
          <button
            onClick={() => setSearchQuery('')}
            className="absolute right-3 top-3 text-xs text-gray-400 hover:text-white bg-gray-800 px-2 py-1 rounded-md"
          >
            Clear
          </button>
        )}
      </div>

      {/* Content */}
      {loading ? (
        <Loader size="md" />
      ) : filteredUsers.length === 0 ? (
        <div className="text-center py-12 bg-gray-900/40 border border-gray-800/80 rounded-2xl">
          <p className="text-2xl mb-2">👤</p>
          <p className="text-gray-400 font-medium text-sm">No users found</p>
          {searchQuery && (
            <p className="text-xs text-gray-500 mt-1">
              Try adjusting your search query "{searchQuery}"
            </p>
          )}
        </div>
      ) : (
        <div className="space-y-3">
          <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">
            Community Members ({filteredUsers.length})
          </p>
          {filteredUsers.map((user) => (
            <UserCard
              key={user.id}
              user={user}
              onSelectUser={onSelectUser}
            />
          ))}
        </div>
      )}
    </div>
  );
};
