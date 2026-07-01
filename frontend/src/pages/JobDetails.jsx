import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { MapPin, DollarSign, Building, Upload } from 'lucide-react';
import toast from 'react-hot-toast';

const JobDetails = () => {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(true);
  
  // For application
  const [cvFile, setCvFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [applying, setApplying] = useState(false);

  useEffect(() => {
    const fetchJob = async () => {
      try {
        const response = await api.get(`/jobs/${id}`);
        setJob(response.data);
      } catch (error) {
        toast.error('Không thể tải thông tin công việc');
        navigate('/');
      } finally {
        setLoading(false);
      }
    };
    fetchJob();
  }, [id, navigate]);

  const handleApply = async (e) => {
    e.preventDefault();
    if (!cvFile) {
      toast.error('Vui lòng chọn file CV (PDF)');
      return;
    }
    
    try {
      setUploading(true);
      // Upload CV first
      const formData = new FormData();
      formData.append('file', cvFile);
      
      const uploadRes = await api.post('/files/upload-cv', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      const cvUrl = uploadRes.data.url || uploadRes.data.message; // depends on backend response
      
      setUploading(false);
      setApplying(true);
      
      // Apply with CV URL
      await api.post(`/applications/apply/${id}?cvUrl=${encodeURIComponent(cvUrl)}`);
      toast.success('Ứng tuyển thành công!');
      
    } catch (error) {
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra khi ứng tuyển');
      setUploading(false);
      setApplying(false);
    }
  };

  if (loading) return <div className="text-center py-10">Đang tải...</div>;
  if (!job) return null;

  return (
    <div className="max-w-4xl mx-auto">
      <div className="bg-white p-8 rounded-xl shadow-sm border border-gray-100 mb-8">
        <h1 className="text-3xl font-bold text-gray-900 mb-4">{job.title}</h1>
        <div className="flex flex-wrap gap-4 text-gray-600 mb-6">
          <div className="flex items-center">
            <Building size={18} className="mr-2 text-indigo-500" />
            <span>{job.employerName || 'Công ty TNHH'}</span>
          </div>
          <div className="flex items-center">
            <MapPin size={18} className="mr-2 text-indigo-500" />
            <span>{job.location}</span>
          </div>
          <div className="flex items-center text-green-600 font-medium">
            <DollarSign size={18} className="mr-1" />
            <span>{job.salary}</span>
          </div>
        </div>
        
        <div className="mt-8">
          <h2 className="text-xl font-bold mb-4">Mô tả công việc</h2>
          <div className="prose max-w-none text-gray-700 whitespace-pre-wrap">
            {job.description}
          </div>
        </div>
      </div>

      {user?.role === 'ROLE_CANDIDATE' && job.status !== 'CLOSED' && (
        <div className="bg-white p-8 rounded-xl shadow-sm border border-gray-100">
          <h2 className="text-2xl font-bold mb-6">Nộp hồ sơ ứng tuyển</h2>
          <form onSubmit={handleApply} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Tải lên CV (PDF)</label>
              <div className="flex items-center justify-center w-full">
                <label className="flex flex-col items-center justify-center w-full h-32 border-2 border-gray-300 border-dashed rounded-lg cursor-pointer bg-gray-50 hover:bg-gray-100">
                  <div className="flex flex-col items-center justify-center pt-5 pb-6">
                    <Upload className="w-8 h-8 mb-3 text-gray-400" />
                    <p className="mb-2 text-sm text-gray-500">
                      <span className="font-semibold">Nhấn để chọn file</span>
                    </p>
                    <p className="text-xs text-gray-500">Chỉ chấp nhận file PDF</p>
                  </div>
                  <input 
                    type="file" className="hidden" accept=".pdf"
                    onChange={(e) => setCvFile(e.target.files[0])}
                  />
                </label>
              </div>
              {cvFile && <p className="mt-2 text-sm text-green-600">Đã chọn: {cvFile.name}</p>}
            </div>
            
            <button 
              type="submit" disabled={uploading || applying || !cvFile}
              className="w-full flex justify-center py-3 px-4 border border-transparent rounded-md shadow-sm text-base font-medium text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none disabled:bg-gray-400"
            >
              {uploading ? 'Đang tải lên CV...' : applying ? 'Đang nộp hồ sơ...' : 'Nộp hồ sơ ngay'}
            </button>
          </form>
        </div>
      )}

      {!user && (
        <div className="bg-indigo-50 p-6 rounded-xl text-center">
          <p className="mb-4 text-indigo-800">Vui lòng đăng nhập với tư cách Ứng viên để nộp hồ sơ cho công việc này.</p>
          <button onClick={() => navigate('/login')} className="bg-indigo-600 text-white px-6 py-2 rounded-md font-medium hover:bg-indigo-700">
            Đăng nhập ngay
          </button>
        </div>
      )}
    </div>
  );
};

export default JobDetails;
