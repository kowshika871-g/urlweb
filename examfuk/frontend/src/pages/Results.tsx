import { useState, useEffect } from 'react';
import api from '../services/api';
import * as XLSX from 'xlsx';

interface ResultsProps {
  onBack: () => void;
  onViewDetails: (resultId: string) => void;
}

interface Result {
  id: string;
  examId: string;
  examTitle: string;
  candidateId: string;
  candidateName: string;
  candidateEmail: string;
  totalScore: number;
  percentage: number;
  passed: boolean;
  grade: string;
  timeTaken: number;
  gradedAt: string;
}

export const Results: React.FC<ResultsProps> = ({ onBack, onViewDetails }) => {
  const [results, setResults] = useState<Result[]>([]);
  const [filteredResults, setFilteredResults] = useState<Result[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [userRole, setUserRole] = useState<string>('');
  const [searchTitle, setSearchTitle] = useState('');
  const [searchDate, setSearchDate] = useState('');
  const [searchCandidate, setSearchCandidate] = useState('');

  useEffect(() => {
    const userData = localStorage.getItem('user');
    const user = userData ? JSON.parse(userData) : null;
    setUserRole(user?.role || '');
    fetchResults(user?.role);
  }, []);

  useEffect(() => {
    applyFilters();
  }, [results, searchTitle, searchDate, searchCandidate]);

  const fetchResults = async (role: string) => {
    try {
      setLoading(true);
      setError(null);
      
      const endpoint = role === 'CANDIDATE' ? '/results/my-results' : '/results';
      const response = await api.get(endpoint);
      setResults(response.data.content || []);
      setFilteredResults(response.data.content || []);
    } catch (err: any) {
      console.error('Failed to fetch results:', err);
      setError(err.response?.data?.message || 'Failed to load results');
    } finally {
      setLoading(false);
    }
  };

  const applyFilters = () => {
    let filtered = [...results];

    if (searchTitle) {
      filtered = filtered.filter(r => 
        r.examTitle.toLowerCase().includes(searchTitle.toLowerCase())
      );
    }

    if (searchDate) {
      filtered = filtered.filter(r => {
        const resultDate = new Date(r.gradedAt).toISOString().split('T')[0];
        return resultDate === searchDate;
      });
    }

    if (searchCandidate && userRole !== 'CANDIDATE') {
      filtered = filtered.filter(r => 
        r.candidateName.toLowerCase().includes(searchCandidate.toLowerCase()) ||
        r.candidateEmail.toLowerCase().includes(searchCandidate.toLowerCase())
      );
    }

    setFilteredResults(filtered);
  };

  const exportToExcel = () => {
    const exportData = filteredResults.map(result => ({
      'Exam Title': result.examTitle,
      'Candidate Name': result.candidateName,
      'Candidate Email': result.candidateEmail,
      'Score (%)': result.percentage.toFixed(1),
      'Total Score': result.totalScore,
      'Grade': result.grade,
      'Status': result.passed ? 'Passed' : 'Failed',
      'Time Taken (min)': result.timeTaken,
      'Date': new Date(result.gradedAt).toLocaleString()
    }));

    const ws = XLSX.utils.json_to_sheet(exportData);
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, 'Results');
    
    const fileName = `exam-results-${new Date().toISOString().split('T')[0]}.xlsx`;
    XLSX.writeFile(wb, fileName);
  };

  const getGradeColor = (grade: string) => {
    switch (grade) {
      case 'A': return 'text-green-600 bg-green-100';
      case 'B': return 'text-blue-600 bg-blue-100';
      case 'C': return 'text-yellow-600 bg-yellow-100';
      case 'D': return 'text-orange-600 bg-orange-100';
      case 'F': return 'text-red-600 bg-red-100';
      default: return 'text-gray-600 bg-gray-100';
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
            <h1 className="text-2xl font-bold text-gray-900">
              {userRole === 'CANDIDATE' ? 'My Results' : 'Exam Results'}
            </h1>
          </div>
        </div>
      </nav>

      <div className="container mx-auto px-4 py-8">
        {/* Filters */}
        {!loading && results.length > 0 && (
          <div className="bg-white rounded-lg shadow-md p-6 mb-6">
            <div className="flex justify-between items-center mb-4">
              <h2 className="text-lg font-semibold text-gray-900">Filters</h2>
              <button
                onClick={exportToExcel}
                className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 flex items-center gap-2"
              >
                📥 Export to Excel
              </button>
            </div>
            
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Search by Exam Title
                </label>
                <input
                  type="text"
                  value={searchTitle}
                  onChange={(e) => setSearchTitle(e.target.value)}
                  placeholder="Enter exam title..."
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Search by Date
                </label>
                <input
                  type="date"
                  value={searchDate}
                  onChange={(e) => setSearchDate(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>

              {userRole !== 'CANDIDATE' && (
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Search by Candidate
                  </label>
                  <input
                    type="text"
                    value={searchCandidate}
                    onChange={(e) => setSearchCandidate(e.target.value)}
                    placeholder="Name or email..."
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
              )}
            </div>

            {(searchTitle || searchDate || searchCandidate) && (
              <div className="mt-4 flex items-center justify-between">
                <p className="text-sm text-gray-600">
                  Showing {filteredResults.length} of {results.length} results
                </p>
                <button
                  onClick={() => {
                    setSearchTitle('');
                    setSearchDate('');
                    setSearchCandidate('');
                  }}
                  className="text-sm text-blue-600 hover:text-blue-800"
                >
                  Clear Filters
                </button>
              </div>
            )}
          </div>
        )}

        {loading && (
          <div className="text-center py-12">
            <div className="text-gray-600">Loading results...</div>
          </div>
        )}

        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
            {error}
          </div>
        )}

        {!loading && !error && results.length === 0 && (
          <div className="bg-yellow-50 border border-yellow-200 text-yellow-800 px-6 py-8 rounded-lg text-center">
            <div className="text-4xl mb-4">📊</div>
            <h3 className="text-lg font-semibold mb-2">No Results Yet</h3>
            <p className="text-sm">
              {userRole === 'CANDIDATE' 
                ? 'You haven\'t completed any exams yet.'
                : 'No exam results available.'}
            </p>
          </div>
        )}

        {!loading && !error && filteredResults.length > 0 && (
          <div className="bg-white rounded-lg shadow overflow-hidden">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Exam
                  </th>
                  {userRole !== 'CANDIDATE' && (
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Candidate
                    </th>
                  )}
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Score
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Grade
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Date
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filteredResults.map((result) => (
                  <tr key={result.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-gray-900">
                        {result.examTitle}
                      </div>
                    </td>
                    {userRole !== 'CANDIDATE' && (
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="text-sm text-gray-900">{result.candidateName}</div>
                        <div className="text-xs text-gray-500">{result.candidateEmail}</div>
                      </td>
                    )}
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-semibold text-gray-900">
                        {result.percentage.toFixed(1)}%
                      </div>
                      <div className="text-xs text-gray-500">
                        {result.totalScore} points
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-3 py-1 inline-flex text-sm font-semibold rounded-full ${getGradeColor(result.grade)}`}>
                        {result.grade}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {result.passed ? (
                        <span className="px-2 py-1 inline-flex text-xs font-semibold rounded-full bg-green-100 text-green-800">
                          ✓ Passed
                        </span>
                      ) : (
                        <span className="px-2 py-1 inline-flex text-xs font-semibold rounded-full bg-red-100 text-red-800">
                          ✗ Failed
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {result.gradedAt ? (() => {
                        try {
                          // Handle array format from Spring Boot LocalDateTime
                          if (Array.isArray(result.gradedAt)) {
                            const [year, month, day] = result.gradedAt;
                            return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
                          }
                          // Handle string format
                          const date = new Date(result.gradedAt);
                          return isNaN(date.getTime()) ? 'N/A' : date.toISOString().split('T')[0];
                        } catch {
                          return 'N/A';
                        }
                      })() : 'N/A'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm">
                      <button
                        onClick={() => onViewDetails(result.id)}
                        className="text-blue-600 hover:text-blue-900 font-medium"
                      >
                        View Details
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};
