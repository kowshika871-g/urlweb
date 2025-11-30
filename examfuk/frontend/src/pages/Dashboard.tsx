import { useState, useEffect } from 'react';
import api from '../services/api';

interface DashboardProps {
  onLogout: () => void;
  onNavigate: (page: string) => void;
}

export const Dashboard: React.FC<DashboardProps> = ({ onLogout, onNavigate }) => {
  const [stats, setStats] = useState({
    questions: 0,
    exams: 0,
    assignments: 0
  });
  const [user, setUser] = useState<any>(null);

  useEffect(() => {
    fetchUser();
  }, []);

  useEffect(() => {
    if (user) {
      fetchStats();
    }
  }, [user]);

  const fetchStats = async () => {
    try {
      const userData = localStorage.getItem('user');
      const user = userData ? JSON.parse(userData) : null;
      
      // Only fetch stats if user is RECRUITER or ADMIN
      if (user?.role === 'RECRUITER' || user?.role === 'ADMIN') {
        const [questionsRes, examsRes] = await Promise.all([
          api.get('/questions'),
          api.get('/exams')
        ]);
        setStats({
          questions: questionsRes.data.totalElements || 0,
          exams: examsRes.data.totalElements || 0,
          assignments: 0
        });
      } else {
        // For candidates, show 0 or fetch only their assigned exams
        setStats({
          questions: 0,
          exams: 0,
          assignments: 0
        });
      }
    } catch (err) {
      console.error('Failed to fetch stats:', err);
      // Set default values on error
      setStats({
        questions: 0,
        exams: 0,
        assignments: 0
      });
    }
  };

  const fetchUser = () => {
    const userData = localStorage.getItem('user');
    if (userData) {
      setUser(JSON.parse(userData));
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm">
        <div className="container mx-auto px-4 py-4 flex justify-between items-center">
          <h1 className="text-2xl font-bold text-gray-900">Exam Portal</h1>
          <div className="flex items-center gap-4">
            <span className="text-sm text-gray-600">
              {user?.firstName} {user?.lastName} ({user?.role})
            </span>
            <button
              onClick={onLogout}
              className="px-4 py-2 text-sm text-gray-700 hover:text-gray-900"
            >
              Logout
            </button>
          </div>
        </div>
      </nav>

      <div className="container mx-auto px-4 py-8">
        {/* Only show stats for RECRUITER and ADMIN */}
        {(user?.role === 'RECRUITER' || user?.role === 'ADMIN') && (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div className="bg-white p-6 rounded-lg shadow-md">
              <h3 className="text-lg font-semibold text-gray-900 mb-2">Questions</h3>
              <p className="text-3xl font-bold text-blue-600">{stats.questions}</p>
              <p className="text-sm text-gray-600 mt-2">Total questions in bank</p>
            </div>

            <div className="bg-white p-6 rounded-lg shadow-md">
              <h3 className="text-lg font-semibold text-gray-900 mb-2">Exams</h3>
              <p className="text-3xl font-bold text-green-600">{stats.exams}</p>
              <p className="text-sm text-gray-600 mt-2">Active exams</p>
            </div>

            <div className="bg-white p-6 rounded-lg shadow-md">
              <h3 className="text-lg font-semibold text-gray-900 mb-2">Assignments</h3>
              <p className="text-3xl font-bold text-purple-600">{stats.assignments}</p>
              <p className="text-sm text-gray-600 mt-2">Assigned candidates</p>
            </div>
          </div>
        )}

        {/* Welcome message for candidates */}
        {user?.role === 'CANDIDATE' && (
          <div className="bg-gradient-to-r from-blue-50 to-indigo-50 p-8 rounded-lg shadow-md mb-8">
            <h2 className="text-2xl font-bold text-gray-900 mb-2">
              Welcome, {user?.firstName}! 👋
            </h2>
            <p className="text-gray-700">
              You can take assigned exams and view your results from the quick actions below.
            </p>
          </div>
        )}

        <div className="bg-white rounded-lg shadow-md p-6 mb-8">
          <h2 className="text-xl font-bold text-gray-900 mb-4">Quick Actions</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            {/* Recruiter and Admin can manage questions */}
            {(user?.role === 'RECRUITER' || user?.role === 'ADMIN') && (
              <button
                onClick={() => onNavigate('questions')}
                className="p-6 border-2 border-gray-200 rounded-lg hover:border-blue-500 hover:bg-blue-50 transition-colors text-left"
              >
                <div className="text-3xl mb-2">📝</div>
                <h3 className="font-semibold text-gray-900 mb-1">Manage Questions</h3>
                <p className="text-sm text-gray-600">Create and organize questions</p>
              </button>
            )}

            {/* Recruiter and Admin can create exams */}
            {(user?.role === 'RECRUITER' || user?.role === 'ADMIN') && (
              <button
                onClick={() => onNavigate('create-exam')}
                className="p-6 border-2 border-gray-200 rounded-lg hover:border-green-500 hover:bg-green-50 transition-colors text-left"
              >
                <div className="text-3xl mb-2">📋</div>
                <h3 className="font-semibold text-gray-900 mb-1">Create Exam</h3>
                <p className="text-sm text-gray-600">Build custom exams</p>
              </button>
            )}

            {/* All users can view exams (Candidates see assigned exams) */}
            <button
              onClick={() => onNavigate('exams')}
              className="p-6 border-2 border-gray-200 rounded-lg hover:border-purple-500 hover:bg-purple-50 transition-colors text-left"
            >
              <div className="text-3xl mb-2">📚</div>
              <h3 className="font-semibold text-gray-900 mb-1">
                {user?.role === 'CANDIDATE' ? 'My Exams' : 'View Exams'}
              </h3>
              <p className="text-sm text-gray-600">
                {user?.role === 'CANDIDATE' ? 'Take assigned exams' : 'Manage all exams'}
              </p>
            </button>

            {/* All users can view results */}
            <button
              onClick={() => onNavigate('results')}
              className="p-6 border-2 border-gray-200 rounded-lg hover:border-orange-500 hover:bg-orange-50 transition-colors text-left"
            >
              <div className="text-3xl mb-2">📊</div>
              <h3 className="font-semibold text-gray-900 mb-1">
                {user?.role === 'CANDIDATE' ? 'My Results' : 'View Results'}
              </h3>
              <p className="text-sm text-gray-600">
                {user?.role === 'CANDIDATE' ? 'View your performance' : 'Review all performance'}
              </p>
            </button>

            {/* Only Admin can manage users */}
            {user?.role === 'ADMIN' && (
              <>
                <button
                  onClick={() => onNavigate('users')}
                  className="p-6 border-2 border-gray-200 rounded-lg hover:border-red-500 hover:bg-red-50 transition-colors text-left"
                >
                  <div className="text-3xl mb-2">👥</div>
                  <h3 className="font-semibold text-gray-900 mb-1">Manage Users</h3>
                  <p className="text-sm text-gray-600">Basic user management</p>
                </button>
                
                <button
                  onClick={() => onNavigate('permissions')}
                  className="p-6 border-2 border-gray-200 rounded-lg hover:border-indigo-500 hover:bg-indigo-50 transition-colors text-left"
                >
                  <div className="text-3xl mb-2">🔐</div>
                  <h3 className="font-semibold text-gray-900 mb-1">Manage Permissions</h3>
                  <p className="text-sm text-gray-600">Fine-grained access control</p>
                </button>
              </>
            )}
          </div>
        </div>

        <div className="bg-white rounded-lg shadow-md p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">About the Platform</h2>
          <p className="text-gray-600 mb-4">
            This platform allows you to create and manage technical assessments for candidates with advanced proctoring features.
          </p>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="border border-gray-200 rounded-lg p-4">
              <h3 className="font-semibold text-gray-900 mb-2">🎥 Video Proctoring</h3>
              <p className="text-sm text-gray-600">Webcam and microphone monitoring during exams</p>
            </div>
            <div className="border border-gray-200 rounded-lg p-4">
              <h3 className="font-semibold text-gray-900 mb-2">⏱️ Timed Exams</h3>
              <p className="text-sm text-gray-600">Set custom duration with automatic submission</p>
            </div>
            <div className="border border-gray-200 rounded-lg p-4">
              <h3 className="font-semibold text-gray-900 mb-2">🔒 Secure Environment</h3>
              <p className="text-sm text-gray-600">Fullscreen mode and activity tracking</p>
            </div>
            <div className="border border-gray-200 rounded-lg p-4">
              <h3 className="font-semibold text-gray-900 mb-2">📈 Auto-Grading</h3>
              <p className="text-sm text-gray-600">Instant results with detailed analytics</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
