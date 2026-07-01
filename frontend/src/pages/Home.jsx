import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { Search, MapPin, DollarSign, Building } from 'lucide-react';

const Home = () => {
  const [jobs, setJobs] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);

  const fetchJobs = async () => {
    setLoading(true);
    try {
      const response = await api.get(`/jobs?keyword=${keyword}&page=${page}&size=10`);
      if (response.data.content) {
        setJobs(response.data.content);
        setTotalPages(response.data.totalPages);
      }
    } catch (error) {
      console.error('Error fetching jobs', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchJobs();
  }, [page]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchJobs();
  };

  return (
    <div>
      <div className="bg-indigo-700 text-white p-10 rounded-xl shadow-lg mb-8 text-center">
        <h1 className="text-4xl font-bold mb-4">Tìm kiếm việc làm mơ ước của bạn</h1>
        <p className="text-indigo-200 mb-8 max-w-2xl mx-auto">Hàng ngàn công việc chất lượng đang chờ đón bạn.</p>
        
        <form onSubmit={handleSearch} className="max-w-3xl mx-auto flex gap-2">
          <div className="relative flex-grow">
            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <Search className="h-5 w-5 text-gray-400" />
            </div>
            <input
              type="text"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              className="block w-full pl-10 pr-3 py-4 border border-transparent rounded-lg text-gray-900 placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-white focus:border-transparent sm:text-sm"
              placeholder="Nhập tên công việc, từ khóa..."
            />
          </div>
          <button type="submit" className="bg-indigo-500 hover:bg-indigo-400 text-white font-bold py-4 px-8 rounded-lg shadow transition duration-150">
            Tìm kiếm
          </button>
        </form>
      </div>

      <div className="mb-6">
        <h2 className="text-2xl font-bold text-gray-800">Việc làm mới nhất</h2>
      </div>

      {loading ? (
        <div className="text-center py-10">Đang tải...</div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {jobs.map((job) => (
            <Link to={`/jobs/${job.id}`} key={job.id} className="bg-white rounded-xl shadow-sm hover:shadow-md transition-shadow p-6 border border-gray-100 flex flex-col h-full">
              <div className="flex-grow">
                <h3 className="text-xl font-bold text-gray-900 mb-2 line-clamp-2">{job.title}</h3>
                <div className="flex items-center text-gray-600 mb-2">
                  <Building size={16} className="mr-2" />
                  <span>{job.employerName || 'Công ty TNHH Ẩn Danh'}</span>
                </div>
                <div className="flex items-center text-gray-500 text-sm mb-2">
                  <MapPin size={16} className="mr-2 text-gray-400" />
                  <span>{job.location}</span>
                </div>
                <div className="flex items-center text-green-600 font-medium mb-4">
                  <DollarSign size={16} className="mr-1" />
                  <span>{job.salary}</span>
                </div>
              </div>
              <div className="mt-4 pt-4 border-t border-gray-100">
                <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-medium bg-indigo-100 text-indigo-800">
                  Xem chi tiết
                </span>
              </div>
            </Link>
          ))}
          {jobs.length === 0 && (
            <div className="col-span-full text-center py-10 text-gray-500">
              Không tìm thấy công việc nào phù hợp.
            </div>
          )}
        </div>
      )}

      {totalPages > 1 && (
        <div className="flex justify-center mt-8 space-x-2">
          <button
            onClick={() => setPage(Math.max(0, page - 1))}
            disabled={page === 0}
            className="px-4 py-2 border border-gray-300 rounded-md disabled:opacity-50"
          >
            Trang trước
          </button>
          <span className="px-4 py-2">Trang {page + 1} / {totalPages}</span>
          <button
            onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
            disabled={page === totalPages - 1}
            className="px-4 py-2 border border-gray-300 rounded-md disabled:opacity-50"
          >
            Trang sau
          </button>
        </div>
      )}
    </div>
  );
};

export default Home;
