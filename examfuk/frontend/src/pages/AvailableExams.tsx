import { useState, useEffect } from 'react';
import api from '../services/api';

interface AvailableExamsProps {
  onBack: () => void;
  onTakeExam: (examId: string) => void;
}

interface Exam {
  id: string;
  title: string;
  description: string;
  duration: number;
  passingScore: number;
  totalQuestions: number;
  totalPoints: number;
  createdAt: string;
  isActive: boolean;
}

export const AvailableExams: React.FC<AvailableExamsProps> = ({ onBack, onTakeExam }) => {
  const [exams, setExams] = useState<Exam[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchAvailableExams();
  }, []);

  const fetchAvailableExams = async () => {
    try {
      setLoading(true);
      setError(null);
      const response = await api.get('/exams/available');
      setExams(response.data.content || []);
    } catch (err: any) {
      console.error('Failed to fetch available exams:', err);
      setError(err.response?.data?.message || 'Failed to load available exams');
    } finally {
      setLoading(false);
    }
  };

  const handleStartExam = (examId: string) => {
    if (window.confirm('Are you ready to start this exam? Once started, the timer will begin.')) {
      onTakeExam(examId);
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
            <h1 className="text-2xl font-bold text-gray-900">Available Exams</h1>
          </div>
        </div>
      </nav>

      <div className="container mx-auto px-4 py-8">
        {loading && (
          <div className="text-center py-12">
            <div className="text-gray-600">Loading available exams...</div>
          </div>
        )}

        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
            {error}
          </div>
        )}

        {!loading && !error && exams.length === 0 && (
          <div className="bg-yellow-50 border border-yellow-200 text-yellow-800 px-6 py-8 rounded-lg text-center">
            <div className="text-4xl mb-4">📚</div>
            <h3 className="text-lg font-semibold mb-2">No Exams Available</h3>
            <p className="text-sm">There are currently no active exams. Please check back later.</p>
          </div>
        )}

        {!loading && !error && exams.length > 0 && (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {exams.map((exam) => (
              <div
                key={exam.id}
                className="bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow overflow-hidden"
              >
                <div className="p-6">
                  <div className="flex items-start justify-between mb-4">
                    <h3 className="text-xl font-bold text-gray-900 flex-1">
                      {exam.title}
                    </h3>
                    {exam.isActive && (
                      <span className="px-2 py-1 bg-green-100 text-green-800 text-xs font-semibold rounded">
                        Active
                      </span>
                    )}
                  </div>

                  {exam.description && (
                    <p className="text-gray-600 text-sm mb-4 line-clamp-3">
                      {exam.description}
                    </p>
                  )}

                  <div className="space-y-2 mb-6">
                    <div className="flex items-center text-sm text-gray-600">
                      <span className="mr-2">⏱️</span>
                      <span>Duration: {exam.duration} minutes</span>
                    </div>
                    <div className="flex items-center text-sm text-gray-600">
                      <span className="mr-2">📝</span>
                      <span>Questions: {exam.totalQuestions || 'N/A'}</span>
                    </div>
                    <div className="flex items-center text-sm text-gray-600">
                      <span className="mr-2">🎯</span>
                      <span>Passing Score: {exam.passingScore}%</span>
                    </div>
                    <div className="flex items-center text-sm text-gray-600">
                      <span className="mr-2">💯</span>
                      <span>Total Points: {exam.totalPoints || 'N/A'}</span>
                    </div>
                  </div>

                  <button
                    onClick={() => handleStartExam(exam.id)}
                    className="w-full px-4 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors font-semibold"
                  >
                    Start Exam
                  </button>
                </div>

                <div className="bg-gray-50 px-6 py-3 border-t border-gray-200">
                  <p className="text-xs text-gray-500">
                    Created: {new Date(exam.createdAt).toLocaleDateString()}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
