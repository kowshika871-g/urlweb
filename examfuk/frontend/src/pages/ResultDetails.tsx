import { useState, useEffect } from 'react';
import api from '../services/api';

interface ResultDetailsProps {
  resultId: string;
  onBack: () => void;
}

interface QuestionResult {
  questionId: string;
  questionContent: string;
  questionType: string;
  answer: string;
  correctAnswer: string;
  isCorrect: boolean | null;
  pointsEarned: number;
  pointsPossible: number;
}

interface ResultDetail {
  id: string;
  examTitle: string;
  candidateName: string;
  candidateEmail: string;
  totalScore: number;
  percentage: number;
  passed: boolean;
  grade: string;
  timeTaken: number;
  totalQuestions: number;
  correctAnswers: number;
  questionResults: QuestionResult[];
  gradedAt: string;
}

export const ResultDetails: React.FC<ResultDetailsProps> = ({ resultId, onBack }) => {
  const [result, setResult] = useState<ResultDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchResultDetails();
  }, [resultId]);

  const fetchResultDetails = async () => {
    try {
      setLoading(true);
      setError(null);
      const response = await api.get(`/results/${resultId}`);
      setResult(response.data);
    } catch (err: any) {
      console.error('Failed to fetch result details:', err);
      setError(err.response?.data?.message || 'Failed to load result details');
    } finally {
      setLoading(false);
    }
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

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-gray-600">Loading result details...</div>
      </div>
    );
  }

  if (error || !result) {
    return (
      <div className="min-h-screen bg-gray-50">
        <nav className="bg-white shadow-sm">
          <div className="container mx-auto px-4 py-4">
            <button onClick={onBack} className="text-gray-600 hover:text-gray-900">
              ← Back
            </button>
          </div>
        </nav>
        <div className="container mx-auto px-4 py-8">
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
            {error || 'Result not found'}
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm">
        <div className="container mx-auto px-4 py-4">
          <button
            onClick={onBack}
            className="text-gray-600 hover:text-gray-900"
          >
            ← Back to Results
          </button>
        </div>
      </nav>

      <div className="container mx-auto px-4 py-8 max-w-5xl">
        {/* Result Summary Card */}
        <div className="bg-white rounded-lg shadow-lg p-8 mb-6">
          <div className="flex justify-between items-start mb-6">
            <div>
              <h1 className="text-3xl font-bold text-gray-900 mb-2">
                {result.examTitle}
              </h1>
              <p className="text-gray-600">
                {result.candidateName} • {result.candidateEmail}
              </p>
              <p className="text-sm text-gray-500 mt-1">
                Completed on {new Date(result.gradedAt).toLocaleString()}
              </p>
            </div>
            <div className="text-right">
              <div className={`inline-flex px-6 py-3 text-3xl font-bold rounded-lg ${getGradeColor(result.grade)}`}>
                {result.grade}
              </div>
            </div>
          </div>

          <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
            <div className="text-center p-4 bg-gray-50 rounded-lg">
              <div className="text-3xl font-bold text-gray-900">
                {result.percentage.toFixed(1)}%
              </div>
              <div className="text-sm text-gray-600 mt-1">Score</div>
            </div>
            <div className="text-center p-4 bg-gray-50 rounded-lg">
              <div className="text-3xl font-bold text-gray-900">
                {result.totalScore}
              </div>
              <div className="text-sm text-gray-600 mt-1">Points</div>
            </div>
            <div className="text-center p-4 bg-gray-50 rounded-lg">
              <div className="text-3xl font-bold text-gray-900">
                {result.correctAnswers}/{result.totalQuestions}
              </div>
              <div className="text-sm text-gray-600 mt-1">Correct</div>
            </div>
            <div className="text-center p-4 bg-gray-50 rounded-lg">
              <div className="text-3xl font-bold text-gray-900">
                {result.timeTaken}
              </div>
              <div className="text-sm text-gray-600 mt-1">Minutes</div>
            </div>
          </div>

          <div className="mt-6 pt-6 border-t border-gray-200">
            {result.passed ? (
              <div className="flex items-center justify-center gap-2 text-green-600">
                <span className="text-2xl">✓</span>
                <span className="text-lg font-semibold">Passed</span>
              </div>
            ) : (
              <div className="flex items-center justify-center gap-2 text-red-600">
                <span className="text-2xl">✗</span>
                <span className="text-lg font-semibold">Failed</span>
              </div>
            )}
          </div>
        </div>

        {/* Question Results */}
        <div className="bg-white rounded-lg shadow-lg p-8">
          <h2 className="text-2xl font-bold text-gray-900 mb-6">Question Breakdown</h2>
          
          <div className="space-y-6">
            {result.questionResults.map((qr, index) => (
              <div
                key={qr.questionId}
                className={`p-6 rounded-lg border-2 ${
                  qr.isCorrect === true
                    ? 'border-green-200 bg-green-50'
                    : qr.isCorrect === false
                    ? 'border-red-200 bg-red-50'
                    : 'border-gray-200 bg-gray-50'
                }`}
              >
                <div className="flex justify-between items-start mb-4">
                  <div className="flex-1">
                    <div className="flex items-center gap-3 mb-2">
                      <span className="text-lg font-bold text-gray-700">
                        Question {index + 1}
                      </span>
                      <span className="px-2 py-1 bg-blue-100 text-blue-800 text-xs font-semibold rounded">
                        {qr.questionType}
                      </span>
                      {qr.isCorrect === true && (
                        <span className="text-green-600 text-xl">✓</span>
                      )}
                      {qr.isCorrect === false && (
                        <span className="text-red-600 text-xl">✗</span>
                      )}
                    </div>
                    <p className="text-gray-900 text-lg">{qr.questionContent}</p>
                  </div>
                  <div className="text-right ml-4">
                    <div className="text-lg font-bold text-gray-900">
                      {qr.pointsEarned}/{qr.pointsPossible}
                    </div>
                    <div className="text-xs text-gray-600">points</div>
                  </div>
                </div>

                <div className="space-y-3 mt-4">
                  <div>
                    <div className="text-sm font-semibold text-gray-700 mb-1">
                      Your Answer:
                    </div>
                    <div className={`p-3 rounded ${
                      qr.isCorrect === true
                        ? 'bg-green-100 text-green-900'
                        : qr.isCorrect === false
                        ? 'bg-red-100 text-red-900'
                        : 'bg-gray-100 text-gray-900'
                    }`}>
                      {qr.answer || <span className="italic text-gray-500">No answer provided</span>}
                    </div>
                  </div>

                  {qr.questionType === 'MULTIPLE_CHOICE' && qr.correctAnswer && (
                    <div>
                      <div className="text-sm font-semibold text-gray-700 mb-1">
                        Correct Answer:
                      </div>
                      <div className="p-3 rounded bg-green-100 text-green-900">
                        {qr.correctAnswer}
                      </div>
                    </div>
                  )}

                  {qr.questionType === 'TEXT' && qr.isCorrect === null && (
                    <div className="text-sm text-gray-600 italic">
                      This answer requires manual grading
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};
