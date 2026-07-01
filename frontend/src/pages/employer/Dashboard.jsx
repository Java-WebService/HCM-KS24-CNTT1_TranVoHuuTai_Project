import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../services/api';
import toast from 'react-hot-toast';
import { Plus, Edit, Trash2, Users } from 'lucide-react';

const EmployerDashboard = () => {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedJob, setSelectedJob] = useState(null);
  const [applications, setApplications] = useState([]);
  const [loadingApps, setLoadingApps] = useState(false);

  const extractArray = (data) => {
    if (Array.isArray(data)) return data;
    if (data && Array.isArray(data.content)) return data.content;
    return [];
  };

  const fetchMyJobs = async () => {
    try {
      const response = await api.get('/jobs/my-jobs');
      setJobs(extractArray(response.data));
    } catch (error) {
      console.error('Error fetching jobs:', error);
      toast.error('Lỗi tải danh sách việc làm');
      setJobs([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMyJobs();
  }, []);

  const handleDelete = async (id) => {
    if (window.confirm('Bạn có chắc muốn xóa tin tuyển dụng này?')) {
      try {
        await api.delete(`/jobs/${id}`);
        toast.success('Xóa thành công');
        fetchMyJobs();
      } catch (error) {
        toast.error(error.response?.data?.message || 'Lỗi khi xóa');
      }
    }
  };

  const fetchApplications = async (jobId) => {
    setLoadingApps(true);
    setSelectedJob(jobId);
    try {
      const response = await api.get(`/applications/job/${jobId}`);
      setApplications(extractArray(response.data));
    } catch (error) {
      console.error('Error fetching applications:', error);
      toast.error('Lỗi tải danh sách ứng viên');
      setApplications([]);
    } finally {
      setLoadingApps(false);
    }
  };

  const updateAppStatus = async (appId, status, feedback) => {
    try {
      await api.patch(`/applications/${appId}/status`, { status, feedback });
      toast.success('Cập nhật trạng thái thành công');
      fetchApplications(selectedJob);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Lỗi cập nhật trạng thái');
    }
  };

  return (
    <div className="space-y-8">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold text-gray-900">Quản lý tin tuyển dụng</h1>
        <Link to="/employer/jobs/create" className="bg-indigo-600 text-white px-4 py-2 rounded-md hover:bg-indigo-700 flex items-center">
          <Plus size={18} className="mr-2" /> Đăng tin mới
        </Link>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        {loading ? (
          <div className="p-8 text-center">Đang tải...</div>
        ) : jobs.length === 0 ? (
          <div className="p-8 text-center text-gray-500">
            Bạn chưa đăng tin tuyển dụng nào. Hãy bấm "Đăng tin mới" để bắt đầu!
          </div>
        ) : (
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Tiêu đề</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Trạng thái</th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Hành động</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {jobs.map((job) => (
                <tr key={job.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm font-medium text-gray-900">{job.title}</div>
                    <div className="text-sm text-gray-500">{job.location} • {job.salary}</div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                      (job.isOpen || job.status === 'OPEN') ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                    }`}>
                      {job.isOpen || job.status === 'OPEN' ? 'Đang mở' : 'Đã đóng'}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-3">
                    <button onClick={() => fetchApplications(job.id)} className="text-blue-600 hover:text-blue-900 inline-flex items-center">
                      <Users size={16} className="mr-1" /> Ứng viên
                    </button>
                    <Link to={`/employer/jobs/${job.id}/edit`} className="text-indigo-600 hover:text-indigo-900 inline-flex items-center">
                      <Edit size={16} className="mr-1" /> Sửa
                    </Link>
                    <button onClick={() => handleDelete(job.id)} className="text-red-600 hover:text-red-900 inline-flex items-center">
                      <Trash2 size={16} className="mr-1" /> Xóa
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {selectedJob && (
        <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden mt-8 p-6">
          <h2 className="text-2xl font-bold mb-4">Danh sách ứng viên</h2>
          {loadingApps ? (
            <div className="text-center py-4">Đang tải...</div>
          ) : (
            <div className="space-y-4">
              {applications.length === 0 ? (
                <p className="text-gray-500">Chưa có ứng viên nào nộp hồ sơ.</p>
              ) : (
                applications.map((app) => (
                  <div key={app.id} className="border border-gray-200 rounded-lg p-4">
                    <div className="flex justify-between items-start">
                      <div>
                        <h3 className="font-bold">{app.candidateName || app.candidateEmail}</h3>
                        <p className="text-sm text-gray-500">{app.candidateEmail}</p>
                        <a href={app.cvUrl} target="_blank" rel="noreferrer" className="text-indigo-600 text-sm hover:underline mt-2 inline-block">
                          Xem CV (PDF)
                        </a>
                      </div>
                      <div className="text-right">
                        <span className="inline-block px-2 py-1 bg-gray-100 rounded text-xs font-semibold mb-2">
                          {app.status}
                        </span>
                        <div className="flex flex-wrap gap-2 mt-2">
                          <button onClick={() => updateAppStatus(app.id, 'REVIEWING', 'Đang xem xét')} className="text-xs bg-yellow-100 text-yellow-800 px-2 py-1 rounded hover:bg-yellow-200">Xem xét</button>
                          <button onClick={() => updateAppStatus(app.id, 'INTERVIEWING', 'Mời phỏng vấn')} className="text-xs bg-blue-100 text-blue-800 px-2 py-1 rounded hover:bg-blue-200">Phỏng vấn</button>
                          <button onClick={() => updateAppStatus(app.id, 'ACCEPTED', 'Đã trúng tuyển')} className="text-xs bg-green-100 text-green-800 px-2 py-1 rounded hover:bg-green-200">Nhận</button>
                          <button onClick={() => updateAppStatus(app.id, 'REJECTED', 'Không phù hợp')} className="text-xs bg-red-100 text-red-800 px-2 py-1 rounded hover:bg-red-200">Từ chối</button>
                        </div>
                      </div>
                    </div>
                  </div>
                ))
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default EmployerDashboard;
