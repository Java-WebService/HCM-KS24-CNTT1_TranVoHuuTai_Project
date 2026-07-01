import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import toast from 'react-hot-toast';

const ForgotPassword = () => {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [newPassword, setNewPassword] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const response = await api.post('/auth/forgot-password', { email });
      toast.success('Đã reset mật khẩu thành công');
      // Backend returns message containing new password for testing
      setNewPassword(response.data.message);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Lỗi khi reset mật khẩu');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-md mx-auto mt-10 bg-white p-8 border border-gray-200 rounded-lg shadow-sm">
      <h2 className="text-2xl font-bold text-center mb-6">Quên mật khẩu</h2>
      {newPassword ? (
        <div className="bg-green-50 border border-green-200 text-green-800 p-4 rounded-md">
          <p className="font-medium text-center">{newPassword}</p>
          <div className="mt-4 text-center">
            <Link to="/login" className="text-indigo-600 hover:text-indigo-500 font-medium">Quay lại đăng nhập</Link>
          </div>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700">Email của bạn</label>
            <input 
              type="email" required value={email} onChange={e => setEmail(e.target.value)}
              className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 p-2 border"
            />
          </div>
          <button 
            type="submit" disabled={loading}
            className="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none disabled:bg-gray-400"
          >
            {loading ? 'Đang xử lý...' : 'Lấy lại mật khẩu'}
          </button>
        </form>
      )}
    </div>
  );
};

export default ForgotPassword;
