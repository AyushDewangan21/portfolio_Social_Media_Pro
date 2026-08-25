import { useAuth } from '../context/AuthContext';

export const Navbar = ({ activeTab, setActiveTab, onOpenCreatePost }) => {
  const { user, logout } = useAuth();

  return (
    <header className="sticky top-0 z-40 bg-[#0c121e]/90 backdrop-blur-md border-b border-gray-800/80 px-4 sm:px-8 py-3.5">
      <div className="max-w-5xl mx-auto flex items-center justify-between">
        {/* Brand */}
        <div 
          onClick={() => setActiveTab('feed')}
          className="flex items-center gap-2.5 cursor-pointer group"
        >
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-indigo-600 via-pink-500 to-amber-400 p-[2px] shadow-lg shadow-indigo-500/20 group-hover:scale-105 transition-transform">
            <div className="w-full h-full text-sm  rounded-[10px] flex items-center justify-center text-white font-bold ">
              SMP
            </div>
          </div>
          <span className="font-extrabold text-xl tracking-tight bg-gradient-to-r from-gray-100 to-gray-300 bg-clip-text text-transparent hidden sm:inline">
            SocialMediaPro
          </span>
        </div>

        {/* Navigation Actions */}
        <div className="flex items-center gap-2 sm:gap-4">
          <button
            onClick={() => setActiveTab('feed')}
            className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition-all cursor-pointer ${
              activeTab === 'feed'
                ? 'bg-indigo-600/20 text-indigo-400 border border-indigo-500/30'
                : 'text-gray-400 hover:text-gray-200 hover:bg-gray-800/50'
            }`}
          >
            🏠 Feed
          </button>

          <button
            onClick={() => setActiveTab('users')}
            className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition-all cursor-pointer ${
              activeTab === 'users'
                ? 'bg-indigo-600/20 text-indigo-400 border border-indigo-500/30'
                : 'text-gray-400 hover:text-gray-200 hover:bg-gray-800/50'
            }`}
          >
            👥 Users
          </button>

          <button
            onClick={onOpenCreatePost}
            className="px-3.5 py-2 rounded-xl text-sm font-semibold bg-gradient-to-r from-indigo-600 to-pink-600 hover:from-indigo-500 hover:to-pink-500 text-white shadow-md shadow-indigo-500/20 active:scale-95 transition-all cursor-pointer flex items-center gap-1.5"
          >
            <span>✨</span>
            <span className="hidden sm:inline">New Post</span>
          </button>

          <button
            onClick={() => setActiveTab('profile')}
            className={`flex items-center gap-2 px-2.5 py-1.5 rounded-xl transition-all cursor-pointer ${
              activeTab === 'profile'
                ? 'bg-gray-800 text-indigo-400 border border-gray-700'
                : 'text-gray-300 hover:bg-gray-800/60'
            }`}
          >
            <img
              src={user?.avatarUrl || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150'}
              alt={user?.username}
              className="w-7 h-7 rounded-full object-cover ring-2 ring-indigo-500/40"
            />
            <span className="text-sm font-medium hidden md:inline">@{user?.username}</span>
          </button>

          <button
            onClick={logout}
            title="Logout"
            className="p-2 text-gray-400 hover:text-red-400 hover:bg-red-500/10 rounded-xl transition-all cursor-pointer"
          >
            🚪
          </button>
        </div>
      </div>
    </header>
  );
};
