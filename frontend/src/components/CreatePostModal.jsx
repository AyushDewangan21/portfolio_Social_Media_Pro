import { useState } from 'react';
import { apiFetch, uploadMedia } from '../services/api';

export const CreatePostModal = ({ isOpen, onClose, onPostCreated }) => {
  const [caption, setCaption] = useState('');
  const [imageUrl, setImageUrl] = useState('');
  const [selectedFile, setSelectedFile] = useState(null);
  const [preview, setPreview] = useState('');
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);

  if (!isOpen) return null;

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      setSelectedFile(file);
      setPreview(URL.createObjectURL(file));
      setImageUrl('');
    }
  };

  const sampleImages = [
    'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800',
    'https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?w=800',
    'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800',
    'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800',
  ];

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setUploading(true);

    try {
      let finalUrl = imageUrl;
      if (selectedFile) {
        finalUrl = await uploadMedia(selectedFile);
      }

      if (!finalUrl) {
        throw new Error('Please select an image file or choose a sample image!');
      }

      const post = await apiFetch('/posts', {
        method: 'POST',
        body: JSON.stringify({ imageUrl: finalUrl, caption }),
      });

      onPostCreated(post);
      onClose();
      setCaption('');
      setImageUrl('');
      setSelectedFile(null);
      setPreview('');
    } catch (err) {
      setError(err.message || 'Failed to create post');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-[#111726] border border-gray-800 rounded-2xl max-w-lg w-full overflow-hidden shadow-2xl animate-in fade-in zoom-in duration-200">
        <div className="flex items-center justify-between p-4 border-b border-gray-800">
          <h3 className="font-bold text-lg text-gray-100">Create New Post</h3>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-white text-xl font-bold p-1 cursor-pointer"
          >
            ✕
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-5 space-y-4">
          {error && (
            <div className="p-3 bg-red-500/10 border border-red-500/30 rounded-xl text-red-400 text-xs font-semibold">
              {error}
            </div>
          )}

          {/* File Upload / Preview Box */}
          <div>
            <label className="block text-xs font-bold text-gray-400 uppercase tracking-wider mb-2">
              Post Image
            </label>
            
            {preview || imageUrl ? (
              <div className="relative aspect-video bg-black/40 rounded-xl overflow-hidden mb-2 group">
                <img src={preview || imageUrl} alt="Preview" className="w-full h-full object-cover" />
                <button
                  type="button"
                  onClick={() => { setPreview(''); setImageUrl(''); setSelectedFile(null); }}
                  className="absolute top-2 right-2 bg-black/70 text-white p-1 rounded-lg text-xs hover:bg-red-600 transition-colors"
                >
                  Remove
                </button>
              </div>
            ) : (
              <div className="border-2 border-dashed border-gray-800 hover:border-indigo-500/50 rounded-xl p-6 text-center cursor-pointer transition-colors relative">
                <input
                  type="file"
                  accept="image/*"
                  onChange={handleFileChange}
                  className="absolute inset-0 opacity-0 cursor-pointer"
                />
                <span className="text-3xl block mb-2">🖼️</span>
                <p className="text-sm font-semibold text-gray-300">Click to upload an image</p>
                <p className="text-xs text-gray-500 mt-1">PNG, JPG, WEBP up to 10MB</p>
              </div>
            )}

            {/* Quick Sample Selector */}
            {!preview && !imageUrl && (
              <div className="mt-3">
                <span className="text-xs text-gray-500 block mb-1.5">Or select a quick sample image:</span>
                <div className="grid grid-cols-4 gap-2">
                  {sampleImages.map((url, idx) => (
                    <img
                      key={idx}
                      src={url}
                      alt={`Sample ${idx}`}
                      onClick={() => setImageUrl(url)}
                      className="h-14 w-full object-cover rounded-lg border border-gray-800 hover:border-indigo-500 cursor-pointer transition-all hover:scale-105"
                    />
                  ))}
                </div>
              </div>
            )}
          </div>

          {/* Caption Input */}
          <div>
            <label className="block text-xs font-bold text-gray-400 uppercase tracking-wider mb-2">
              Caption
            </label>
            <textarea
              rows={3}
              placeholder="Write a caption..."
              value={caption}
              onChange={(e) => setCaption(e.target.value)}
              className="w-full bg-gray-900 border border-gray-800 rounded-xl p-3 text-sm text-gray-100 placeholder-gray-500 focus:outline-none focus:border-indigo-500 resize-none"
            />
          </div>

          <div className="flex justify-end gap-3 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-sm font-semibold text-gray-400 hover:text-white rounded-xl transition-all cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={uploading}
              className="px-5 py-2 text-sm font-semibold bg-gradient-to-r from-indigo-600 to-pink-600 hover:from-indigo-500 hover:to-pink-500 text-white rounded-xl shadow-lg shadow-indigo-500/25 active:scale-95 disabled:opacity-50 transition-all cursor-pointer"
            >
              {uploading ? 'Publishing...' : 'Share Post'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
