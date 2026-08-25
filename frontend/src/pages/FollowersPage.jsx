import { useState, useEffect } from 'react';
import { apiFetch } from '../services/api';
import { UserCard } from '../components/UserCard';
import { Loader } from '../components/Loader';

export const FollowersPage = ({ userId, initialTab = 'followers', onSelectUser, onBack }) => {
  const [activeTab, setActiveTab] = useState(initialTab);
  const [usersList, setUsersList] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchUsers = async () => {
    try {
      setLoading(true);
      const endpoint = activeTab === 'followers' ? `/users/${userId}/followers` : `/users/${userId}/following`;
      const data = await apiFetch(endpoint);
      setUsersList(data || []);
    } catch (err) {
      console.error('Failed to fetch user list:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (userId) fetchUsers();
  }, [userId, activeTab]);

  return (
    <div className="max-w-xl mx-auto py-6 px-4">
      {/* Top Header */}
      <div className="flex items-center gap-3 mb-6">
        <button
          onClick={onBack}
          className="p-2 text-gray-400 hover:text-white bg-gray-900 border border-gray-800 rounded-xl cursor-pointer"
        >
          ← Back
        </button>
        <h2 className="text-xl font-bold text-gray-100">Connections</h2>
      </div>

      {/* Tabs */}
      <div className="flex bg-gray-900/90 p-1 rounded-xl border border-gray-800 mb-6">
        <button
          onClick={() => setActiveTab('followers')}
          className={`flex-1 py-2 text-xs font-bold rounded-lg transition-all cursor-pointer ${
            activeTab === 'followers' ? 'bg-indigo-600 text-white shadow-md' : 'text-gray-400 hover:text-gray-200'
          }`}
        >
          Followers
        </button>
        <button
          onClick={() => setActiveTab('following')}
          className={`flex-1 py-2 text-xs font-bold rounded-lg transition-all cursor-pointer ${
            activeTab === 'following' ? 'bg-indigo-600 text-white shadow-md' : 'text-gray-400 hover:text-gray-200'
          }`}
        >
          Following
        </button>
      </div>

      {/* List */}
      {loading ? (
        <Loader size="md" />
      ) : usersList.length === 0 ? (
        <div className="text-center py-12 text-gray-400 text-sm">
          No {activeTab} found.
        </div>
      ) : (
        <div className="space-y-3">
          {usersList.map((user) => (
            <UserCard
              key={user.id}
              user={user}
              initialFollowing={activeTab === 'following'}
              onSelectUser={onSelectUser}
            />
          ))}
        </div>
      )}
    </div>
  );
};
