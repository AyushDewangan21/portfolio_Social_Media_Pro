import { useState } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Navbar } from './components/Navbar';
import { CreatePostModal } from './components/CreatePostModal';
import { AuthPage } from './pages/AuthPage';
import { FeedPage } from './pages/FeedPage';
import { ProfilePage } from './pages/ProfilePage';
import { FollowersPage } from './pages/FollowersPage';
import { UsersPage } from './pages/UsersPage';
import { Loader } from './components/Loader';

function MainApp() {
  const { user, loading } = useAuth();
  const [activeTab, setActiveTab] = useState('feed'); // 'feed' | 'profile' | 'followers' | 'users'
  const [selectedUsername, setSelectedUsername] = useState(null);
  const [followersUserId, setFollowersUserId] = useState(null);
  const [followersTabType, setFollowersTabType] = useState('followers');
  const [isCreatePostOpen, setIsCreatePostOpen] = useState(false);

  if (loading) {
    return (
      <div className="min-h-screen bg-[#090d16] flex items-center justify-center">
        <Loader size="lg" />
      </div>
    );
  }

  if (!user) {
    return <AuthPage />;
  }

  const handleSelectUser = (username) => {
    setSelectedUsername(username);
    setActiveTab('profile');
  };

  const handleOpenFollowers = (userId, tabType) => {
    setFollowersUserId(userId);
    setFollowersTabType(tabType);
    setActiveTab('followers');
  };

  return (
    <div className="min-h-screen bg-[#090d16] text-gray-100 flex flex-col font-sans selection:bg-indigo-500 selection:text-white">
      <Navbar
        activeTab={activeTab}
        setActiveTab={(tab) => {
          if (tab === 'profile') setSelectedUsername(user.username);
          setActiveTab(tab);
        }}
        onOpenCreatePost={() => setIsCreatePostOpen(true)}
      />

      <main className="flex-1 pb-12">
        {activeTab === 'feed' && (
          <FeedPage
            onSelectUser={handleSelectUser}
            onOpenCreatePost={() => setIsCreatePostOpen(true)}
          />
        )}

        {activeTab === 'users' && (
          <UsersPage
            onSelectUser={handleSelectUser}
          />
        )}

        {activeTab === 'profile' && (
          <ProfilePage
            username={selectedUsername || user.username}
            onSelectUser={handleSelectUser}
            onOpenFollowers={handleOpenFollowers}
          />
        )}

        {activeTab === 'followers' && (
          <FollowersPage
            userId={followersUserId}
            initialTab={followersTabType}
            onSelectUser={handleSelectUser}
            onBack={() => setActiveTab('profile')}
          />
        )}
      </main>

      <CreatePostModal
        isOpen={isCreatePostOpen}
        onClose={() => setIsCreatePostOpen(false)}
        onPostCreated={() => {
          setActiveTab('feed');
        }}
      />
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <MainApp />
    </AuthProvider>
  );
}
