import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../services/api';
import toast from 'react-hot-toast';

const CandidateApplications = () => {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchApplications = async () => {
      try {
        const response = await api.get('/applications/my-applications');
        // Backend returns a Spring Page object: { content: [...], totalPages, ... }
        const data = response.data;
        if (Array.isArray(data)) {
          setApplications(data);
        } else if (data && Array.isArray(data.content)) {
          setApplications(data.content);
        } else {
          setApplications([]);
        }
      } catch (error) {
        console.error('Error fetching applications:', error);
        toast.error('Lỗi tải danh sách hồ sơ đã nộp');
        setApplications([]);
      } finally {
        setLoading(false);
      }
    };
    fetchApplications();
  }, []);

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING': return 'bg-gray-100 text-gray-800';
      case 'REVIEWING': return 'bg-yellow-100 text-yellow-800';
      case 'INTERVIEWING': return 'bg-blue-100 text-blue-800';
      case 'ACCEPTED': return 'bg-green-100 text-green-800';
      case 'REJECTED': return 'bg-red-100 text-red-800';
      default: return 'bg-gray-100 text-gray-800';
    }
  };

  const getStatusLabel = (status) => {
    switch (status) {
      case 'PENDING': return 'Chờ xử lý';
      case 'REVIEWING': return 'Đang xem xét';
      case 'INTERVIEWING': return 'Phỏng vấn';
      case 'ACCEPTED': return 'Đã chấp nhận';
      case 'REJECTED': return 'Bị từ chối';
      default: return status;
    }
  };

  return (
    <div>
      <h1 className="text-3xl font-bold text-gray-900 mb-8">Hồ sơ đã ứng tuyển</h1>
      
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        {loading ? (
          <div className="p-8 text-center">Đang tải...</div>
        ) : (
          <div className="divide-y divide-gray-200">
            {applications.length === 0 ? (
              <div className="p-8 text-center text-gray-500">
                Bạn chưa nộp hồ sơ nào. <Link to="/" className="text-indigo-600 hover:underline">Tìm việc ngay</Link>
              </div>
            ) : (
              applications.map((app) => (
                <div key={app.id} className="p-6 hover:bg-gray-50 transition-colors">
                  <div className="flex justify-between items-start mb-4">
                    <div>
                      <Link to={`/jobs/${app.jobId}`} className="text-xl font-bold text-indigo-600 hover:underline">
                        {app.jobTitle || 'Công việc #' + app.jobId}
                      </Link>
                      <div className="text-gray-500 text-sm mt-1">
                        Ngày nộp: {app.appliedAt ? new Date(app.appliedAt).toLocaleDateString('vi-VN') : (app.createdAt ? new Date(app.createdAt).toLocaleDateString('vi-VN') : 'N/A')}
                      </div>
                    </div>
                    <span className={`px-3 py-1 rounded-full text-xs font-semibold ${getStatusColor(app.status)}`}>
                      {getStatusLabel(app.status)}
                    </span>
                  </div>
                  
                  <div className="bg-gray-50 rounded p-4 border border-gray-100">
                    <p className="text-sm">
                      <span className="font-semibold">CV đã nộp: </span>
                      <a href={app.cvUrl} target="_blank" rel="noreferrer" className="text-indigo-600 hover:underline">
                        Xem CV
                      </a>
                    </p>
                    {(app.feedback || app.employerFeedback) && (
                      <div className="mt-3 pt-3 border-t border-gray-200">
                        <span className="font-semibold text-sm">Phản hồi từ Nhà tuyển dụng: </span>
                        <p className="text-gray-700 italic mt-1 text-sm">"{app.feedback || app.employerFeedback}"</p>
                      </div>
                    )}
                  </div>
                </div>
              ))
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default CandidateApplications;
