import { useState, useEffect, useRef } from 'react';
import api from '../services/api';

interface Question {
  id: string;
  questionId: string;
  type: string;
  content: string;
  questionContent?: string;
  options?: string[];
  orderNum: number;
}

interface ExamInterfaceProps {
  examId: string;
  onComplete: (resultId?: string) => void;
}

export const ExamInterface: React.FC<ExamInterfaceProps> = ({ examId, onComplete }) => {
  const [exam, setExam] = useState<any>(null);
  const [questions, setQuestions] = useState<Question[]>([]);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [answers, setAnswers] = useState<Map<string, string>>(new Map());
  const [timeRemaining, setTimeRemaining] = useState(0);
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  const timerRef = useRef<number | null>(null);

  useEffect(() => {
    startExam();
    return () => {
      cleanup();
    };
  }, []);

  useEffect(() => {
    if (timeRemaining > 0) {
      timerRef.current = setTimeout(() => {
        setTimeRemaining(timeRemaining - 1);
      }, 1000);
    } else if (timeRemaining === 0 && sessionId) {
      handleSubmit();
    }
    return () => {
      if (timerRef.current) clearTimeout(timerRef.current);
    };
  }, [timeRemaining]);

  const startExam = async () => {
    try {
      // Enter fullscreen
      try {
        await enterFullscreen();
      } catch (fullscreenErr) {
        console.warn('Fullscreen denied, continuing in normal mode');
      }
      
      // Start exam session
      const response = await api.post(`/sessions/start`, { examId });
      setSessionId(response.data.id);
      setExam(response.data.exam);
      
      // Map questions to ensure content is available
      const mappedQuestions = response.data.exam.questions.map((q: any) => ({
        ...q,
        content: q.content || q.questionContent,
        type: q.questionType || q.type
      })).sort((a: Question, b: Question) => a.orderNum - b.orderNum);
      
      setQuestions(mappedQuestions);
      setTimeRemaining(response.data.exam.duration * 60);
      setLoading(false);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to start exam');
      setLoading(false);
    }
  };

  const enterFullscreen = async () => {
    try {
      await document.documentElement.requestFullscreen();
      setIsFullscreen(true);
    } catch (err) {
      console.error('Failed to enter fullscreen:', err);
    }
  };

  const cleanup = () => {
    if (document.fullscreenElement) {
      document.exitFullscreen();
    }
    if (timerRef.current) {
      clearTimeout(timerRef.current);
    }
  };

  const handleAnswerChange = async (questionId: string, answer: string) => {
    const newAnswers = new Map(answers);
    newAnswers.set(questionId, answer);
    setAnswers(newAnswers);

    // Auto-save answer
    if (sessionId) {
      try {
        await api.post(`/sessions/${sessionId}/answer`, {
          questionId: currentQuestion.questionId || questionId,
          answer
        });
      } catch (err) {
        console.error('Failed to save answer:', err);
      }
    }
  };

  const handleSubmit = async () => {
    if (!sessionId) return;

    try {
      const response = await api.post(`/sessions/${sessionId}/submit`);
      cleanup();
      
      // Redirect to result details if resultId is returned
      if (response.data.resultId) {
        onComplete(response.data.resultId);
      } else {
        onComplete();
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to submit exam');
    }
  };

  const formatTime = (seconds: number) => {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const secs = seconds % 60;
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
  };

  const currentQuestion = questions[currentQuestionIndex];

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-900 flex items-center justify-center">
        <div className="text-white text-xl">Starting exam...</div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-gray-900 flex items-center justify-center">
        <div className="bg-white rounded-lg p-8 max-w-md">
          <h2 className="text-xl font-bold text-red-600 mb-4">Error</h2>
          <p className="text-gray-700 mb-4">{error}</p>
          <button
            onClick={() => onComplete()}
            className="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
          >
            Exit
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-900 text-white">
      {/* Header with Timer */}
      <div className="bg-gray-800 border-b border-gray-700 p-4">
        <div className="container mx-auto flex justify-between items-center">
          <div>
            <h1 className="text-xl font-bold">{exam?.title}</h1>
            <p className="text-sm text-gray-400">
              Question {currentQuestionIndex + 1} of {questions.length}
            </p>
          </div>
          
          {/* Timer */}
          <div className="text-center">
            <div className="text-2xl font-mono font-bold">
              {formatTime(timeRemaining)}
            </div>
            <div className="text-xs text-gray-400">Time Remaining</div>
          </div>
        </div>
      </div>

      {/* Question Content */}
      <div className="container mx-auto px-4 py-8">
        <div className="bg-gray-800 rounded-lg p-8 max-w-4xl mx-auto">
          {currentQuestion && (
            <>
              <div className="mb-6">
                <div className="flex items-center gap-2 mb-4">
                  <span className="px-3 py-1 bg-blue-600 text-white text-sm rounded-full">
                    {currentQuestion.type}
                  </span>
                </div>
                <h2 className="text-2xl font-semibold mb-6">
                  {currentQuestion.content || currentQuestion.questionContent}
                </h2>
              </div>

              {/* Answer Options */}
              {currentQuestion.type === 'MULTIPLE_CHOICE' && currentQuestion.options && (
                <div className="space-y-3">
                  {currentQuestion.options.map((option, index) => (
                    <label
                      key={index}
                      className={`block p-4 border-2 rounded-lg cursor-pointer transition-colors ${
                        answers.get(currentQuestion.id) === option
                          ? 'border-blue-500 bg-blue-900/30'
                          : 'border-gray-600 hover:border-gray-500'
                      }`}
                    >
                      <input
                        type="radio"
                        name={`question-${currentQuestion.id}`}
                        value={option}
                        checked={answers.get(currentQuestion.id) === option}
                        onChange={(e) => handleAnswerChange(currentQuestion.id, e.target.value)}
                        className="mr-3"
                      />
                      <span>{option}</span>
                    </label>
                  ))}
                </div>
              )}

              {currentQuestion.type === 'TEXT' && (
                <textarea
                  value={answers.get(currentQuestion.id) || ''}
                  onChange={(e) => handleAnswerChange(currentQuestion.id, e.target.value)}
                  rows={8}
                  className="w-full px-4 py-3 bg-gray-700 border border-gray-600 rounded-lg text-white focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="Type your answer here..."
                />
              )}
            </>
          )}
        </div>

        {/* Navigation */}
        <div className="max-w-4xl mx-auto mt-8 flex justify-between items-center">
          <button
            onClick={() => setCurrentQuestionIndex(Math.max(0, currentQuestionIndex - 1))}
            disabled={currentQuestionIndex === 0}
            className="px-6 py-3 bg-gray-700 text-white rounded-lg hover:bg-gray-600 disabled:bg-gray-800 disabled:cursor-not-allowed"
          >
            ← Previous
          </button>

          <div className="flex gap-2">
            {questions.map((_, index) => (
              <button
                key={index}
                onClick={() => setCurrentQuestionIndex(index)}
                className={`w-10 h-10 rounded-lg font-semibold ${
                  index === currentQuestionIndex
                    ? 'bg-blue-600 text-white'
                    : answers.has(questions[index].id)
                    ? 'bg-green-600 text-white'
                    : 'bg-gray-700 text-gray-300'
                }`}
              >
                {index + 1}
              </button>
            ))}
          </div>

          {currentQuestionIndex === questions.length - 1 ? (
            <button
              onClick={handleSubmit}
              className="px-6 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 font-semibold"
            >
              Submit Exam
            </button>
          ) : (
            <button
              onClick={() => setCurrentQuestionIndex(Math.min(questions.length - 1, currentQuestionIndex + 1))}
              className="px-6 py-3 bg-gray-700 text-white rounded-lg hover:bg-gray-600"
            >
              Next →
            </button>
          )}
        </div>
      </div>

      {/* Fullscreen Warning */}
      {!isFullscreen && (
        <div className="fixed inset-0 bg-black/80 flex items-center justify-center z-50">
          <div className="bg-white text-gray-900 rounded-lg p-8 max-w-md">
            <h3 className="text-xl font-bold mb-4">⚠️ Fullscreen Required</h3>
            <p className="mb-6">
              This exam must be taken in fullscreen mode. Please click the button below to continue.
            </p>
            <button
              onClick={enterFullscreen}
              className="w-full px-4 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
            >
              Enter Fullscreen
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
