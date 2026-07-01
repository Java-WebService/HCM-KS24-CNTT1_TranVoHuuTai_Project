import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api from '../../services/api';
import toast from 'react-hot-toast';

const CreateJob = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    location: '',
    salary: ''
  });
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (id) {
      // Edit mode
      const fetchJob = async () => {
        try {
          const response = await api.get(`/jobs/${id}`);
          setFormData({
            title: response.data.title,
            description: response.data.description,
            location: response.data.location,
            salary: response.data.salary
          });
        } catch (error) {
          toast.error('Lỗi tải thông tin job');
        }
      };
      fetchJob();
    }
  }, [id]);

  const handleChange = (e) => {
    setFormData({...formData, [e.target.name]: e.target.value});
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      if (id) {
        await api.put(`/jobs/${id}`, formData);
        toast.success('Cập nhật thành công');
      } else {
        await api.post('/jobs', formData);
        toast.success('Tạo tin tuyển dụng thành công');
      }
      navigate('/employer');
    } catch (error) {
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto bg-white p-8 rounded-xl shadow-sm border border-gray-200">
      <h1 className="text-2xl font-bold mb-6">{id ? 'Cập nhật tin tuyển dụng' : 'Đăng tin tuyển dụng mới'}</h1>
      <form onSubmit={handleSubmit} className="space-y-6">
        <div>
          <label className="block text-sm font-medium text-gray-700">Tiêu đề công việc</label>
          <input 
            type="text" name="title" required value={formData.title} onChange={handleChange}
            className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 p-2 border"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700">Địa điểm làm việc</label>
          <input 
            type="text" name="location" required value={formData.location} onChange={handleChange}
            className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 p-2 border"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700">Mức lương</label>
          <input 
            type="text" name="salary" required value={formData.salary} onChange={handleChange}
            className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 p-2 border"
            placeholder="VD: 15.000.000 VNĐ, Thỏa thuận..."
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700">Mô tả công việc (Yêu cầu, quyền lợi...)</label>
          <textarea 
            name="description" required rows="6" value={formData.description} onChange={handleChange}
            className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 p-2 border"
          ></textarea>
        </div>
        <div className="flex justify-end space-x-3">
          <button type="button" onClick={() => navigate('/employer')} className="bg-gray-200 text-gray-700 px-4 py-2 rounded-md hover:bg-gray-300">
            Hủy
          </button>
          <button type="submit" disabled={loading} className="bg-indigo-600 text-white px-4 py-2 rounded-md hover:bg-indigo-700 disabled:bg-indigo-400">
            {loading ? 'Đang lưu...' : 'Lưu lại'}
          </button>
        </div>
      </form>
    </div>
  );
};

export default CreateJob;
