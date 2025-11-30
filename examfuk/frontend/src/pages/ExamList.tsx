import { useState, useEffect } from 'react';
import api from '../services/api';

interface ExamListProps {
  onBack: () => void;
  onEditExam?: (examId: string) => void;
}

interface Exam {
  id: string;
  title: string;
  description: string;
  duration: number;
  passingScore: number;
  questionCount: number;
  totalPoints: number;
  createdAt: string;
  updatedAt: string;
  isActive: boolean;
  createdByName: string;
}

export const ExamList: React.FC<ExamListProps> = ({ onBack, onEditExam }) => {
  const [exams, setExams] = useState<Exam[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [filterActive, setFilterActive] = useState<boolean | null>(null);
  const [searchTitle, setSearchTitle] = useState('');

  useEffect(() => {
    fetchExams();
  }, [filterActive]);

  const fetchExams = async () => {
    try {
      setLoading(true);
      setError(null);
      
      const params: any = {};
      if (filterActive !== null) {
        params.isActive = filterActive;
      }
      if (searchTitle) {
        params.title = searchTitle;
      }

      const response = await api.get('/exams', { params });
      console.log('Exams API response:', response.data);
      
      // Handle both paginated and non-paginated responses
      const examData = response.data.content || response.data || [];
      console.log('Exam data:', examData);
      if (examData.length > 0) {
        console.log('First exam createdAt:', examData[0].createdAt, 'Type:', typeof examData[0].createdAt);
      }
      setExams(examData);
    } catch (err: any) {
      console.error('Failed to fetch exams:', err);
      setError(err.response?.data?.message || 'Failed to load exams');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = () => {
    fetchExams();
  };

  const handleToggleActive = async (examId: string, currentStatus: boolean) => {
    try {
      // Optimistically update the UI
      setExams(prevExams => 
        prevExams.map(exam => 
          exam.id === examId ? { ...exam, isActive: !currentStatus } : exam
        )
      );

      const response = await api.patch(`/exams/${examId}/status`, { isActive: !currentStatus });
      console.log('Status update response:', response.data);
      
      // Refresh the list to ensure consistency
      await fetchExams();
    } catch (err: any) {
      console.error('Failed to toggle exam status:', err);
      alert(err.response?.data?.error || 'Failed to update exam status');
      // Revert the optimistic update on error
      fetchExams();
    }
  };

  const handleDeleteExam = async (examId: string, title: string) => {
    if (window.confirm(`Are you sure you want to delete the exam "${title}"? This action cannot be undone.`)) {
      try {
        await api.delete(`/exams/${examId}`);
        // Refresh the list
        fetchExams();
      } catch (err: any) {
        console.error('Failed to delete exam:', err);
        alert('Failed to delete exam');
      }
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm">
        <div className="container mx-auto px-4 py-4 flex justify-between items-center">
          <div className="flex items-center gap-4">
            <button
              onClick={onBack}
              className="text-gray-600 hover:text-gray-900"
            >
              ← Back
            </button>
            <h1 className="text-2xl font-bold text-gray-900">Manage Exams</h1>
          </div>
        </div>
      </nav>

      <div className="container mx-auto px-4 py-8">
        {/* Filters */}
        <div className="bg-white rounded-lg shadow-md p-6 mb-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Search by Title
              </label>
              <div className="flex gap-2">
                <input
                  type="text"
                  value={searchTitle}
                  onChange={(e) => setSearchTitle(e.target.value)}
                  onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
                  placeholder="Enter exam title..."
                  className="flex-1 px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
                <button
                  onClick={handleSearch}
                  className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
                >
                  Search
                </button>
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Filter by Status
              </label>
              <select
                value={filterActive === null ? 'all' : filterActive ? 'active' : 'inactive'}
                onChange={(e) => {
                  const value = e.target.value;
                  setFilterActive(value === 'all' ? null : value === 'active');
                }}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              >
                <option value="all">All Exams</option>
                <option value="active">Active Only</option>
                <option value="inactive">Inactive Only</option>
              </select>
            </div>

            <div className="flex items-end">
              <button
                onClick={() => {
                  setSearchTitle('');
                  setFilterActive(null);
                  fetchExams();
                }}
                className="w-full px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300"
              >
                Clear Filters
              </button>
            </div>
          </div>
        </div>

        {/* Loading State */}
        {loading && (
          <div className="text-center py-12">
            <div className="text-gray-600">Loading exams...</div>
          </div>
        )}

        {/* Error State */}
        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
            {error}
          </div>
        )}

        {/* Empty State */}
        {!loading && !error && exams.length === 0 && (
          <div className="bg-yellow-50 border border-yellow-200 text-yellow-800 px-6 py-8 rounded-lg text-center">
            <div className="text-4xl mb-4">📋</div>
            <h3 className="text-lg font-semibold mb-2">No Exams Found</h3>
            <p className="text-sm">Create your first exam to get started.</p>
          </div>
        )}

        {/* Exams List */}
        {!loading && !error && exams.length > 0 && (
          <div className="bg-white rounded-lg shadow-md overflow-hidden">
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Title
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Duration
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Questions
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Passing Score
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Status
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Created
                    </th>
                    <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {exams.map((exam) => (
                    <tr key={exam.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4">
                        <div className="text-sm font-medium text-gray-900">{exam.title}</div>
                        {exam.description && (
                          <div className="text-sm text-gray-500 truncate max-w-xs">
                            {exam.description}
                          </div>
                        )}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        {exam.duration} min
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        {exam.questionCount || 0}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        {exam.passingScore}%
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <button
                          onClick={() => handleToggleActive(exam.id, exam.isActive)}
                          className={`px-3 py-1 text-xs font-semibold rounded-full ${
                            exam.isActive
                              ? 'bg-green-100 text-green-800 hover:bg-green-200'
                              : 'bg-gray-100 text-gray-800 hover:bg-gray-200'
                          }`}
                        >
                          {exam.isActive ? 'Active' : 'Inactive'}
                        </button>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {exam.createdAt ? (() => {
                          try {
                            // Handle array format from Spring Boot LocalDateTime [year, month, day, hour, minute, second, nano]
                            if (Array.isArray(exam.createdAt)) {
                              const [year, month, day] = exam.createdAt;
                              return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
                            }
                            // Handle string format
                            const date = new Date(exam.createdAt);
                            return isNaN(date.getTime()) ? 'N/A' : date.toISOString().split('T')[0];
                          } catch {
                            return 'N/A';
                          }
                        })() : 'N/A'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                        <button
                          onClick={() => handleDeleteExam(exam.id, exam.title)}
                          className="text-red-600 hover:text-red-900"
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Summary */}
        {!loading && !error && exams.length > 0 && (
          <div className="mt-4 text-sm text-gray-600 text-center">
            Showing {exams.length} exam{exams.length !== 1 ? 's' : ''}
          </div>
        )}
      </div>
    </div>
  );
};
