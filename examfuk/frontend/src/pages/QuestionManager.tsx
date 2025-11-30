import { useState, useEffect } from 'react';
import api from '../services/api';

interface Question {
  id: string;
  type: string;
  topic: string;
  difficulty: string;
  content: string;
  options?: string[];
  correctAnswer?: string;
}

interface QuestionManagerProps {
  onBack: () => void;
}

export const QuestionManager: React.FC<QuestionManagerProps> = ({ onBack }) => {
  const [questions, setQuestions] = useState<Question[]>([]);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  
  // Form state
  const [type, setType] = useState('MULTIPLE_CHOICE');
  const [topic, setTopic] = useState('');
  const [difficulty, setDifficulty] = useState('MEDIUM');
  const [content, setContent] = useState('');
  const [options, setOptions] = useState(['', '', '', '']);
  const [correctAnswer, setCorrectAnswer] = useState('');

  useEffect(() => {
    fetchQuestions();
  }, []);

  const fetchQuestions = async () => {
    try {
      const response = await api.get('/questions');
      setQuestions(response.data.content || []);
    } catch (err) {
      setError('Failed to load questions');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    // Client-side validation
    if (type === 'MULTIPLE_CHOICE') {
      const filledOptions = options.filter(opt => opt.trim() !== '');
      
      if (filledOptions.length < 2) {
        setError('Please provide at least 2 options for multiple choice questions');
        setLoading(false);
        return;
      }

      if (!correctAnswer || correctAnswer.trim() === '') {
        setError('Please select the correct answer from the dropdown');
        setLoading(false);
        return;
      }

      if (!filledOptions.includes(correctAnswer)) {
        setError('The correct answer must match one of the options exactly');
        setLoading(false);
        return;
      }
    }

    try {
      const questionData: any = {
        type,
        topic,
        difficulty,
        content
      };

      if (type === 'MULTIPLE_CHOICE') {
        questionData.options = options.filter(opt => opt.trim() !== '');
        questionData.correctAnswer = correctAnswer;
      }

      await api.post('/questions', questionData);
      
      // Reset form
      setContent('');
      setOptions(['', '', '', '']);
      setCorrectAnswer('');
      setShowForm(false);
      
      // Refresh list
      fetchQuestions();
    } catch (err: any) {
      // Parse backend validation errors
      const errorMessage = err.response?.data?.message || err.response?.data?.error || 'Failed to create question';
      
      // Check for specific validation errors
      if (err.response?.data?.errors) {
        const errors = err.response.data.errors;
        const errorMessages = Object.entries(errors)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join(', ');
        setError(errorMessages);
      } else {
        setError(errorMessage);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (!confirm('Are you sure you want to delete this question?')) return;

    try {
      await api.delete(`/questions/${id}`);
      fetchQuestions();
    } catch (err) {
      setError('Failed to delete question');
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="container mx-auto px-4 max-w-6xl">
        <div className="mb-6 flex justify-between items-center">
          <button
            onClick={onBack}
            className="text-blue-600 hover:text-blue-800 flex items-center"
          >
            ← Back to Dashboard
          </button>
          <button
            onClick={() => setShowForm(!showForm)}
            className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
          >
            {showForm ? 'Cancel' : '+ Add Question'}
          </button>
        </div>

        {error && (
          <div className="mb-4 p-4 bg-red-50 border border-red-200 text-red-700 rounded">
            {error}
          </div>
        )}

        {showForm && (
          <div className="bg-white rounded-lg shadow-md p-6 mb-6">
            <h2 className="text-2xl font-bold text-gray-900 mb-6">Add New Question</h2>
            
            <form onSubmit={handleSubmit} className="space-y-4">
              <div className="grid grid-cols-3 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Type *
                  </label>
                  <select
                    value={type}
                    onChange={(e) => setType(e.target.value)}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg"
                    required
                  >
                    <option value="MULTIPLE_CHOICE">Multiple Choice</option>
                    <option value="TEXT">Text Answer</option>
                    <option value="CODING">Coding Challenge</option>
                  </select>
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Topic *
                  </label>
                  <input
                    type="text"
                    value={topic}
                    onChange={(e) => setTopic(e.target.value)}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg"
                    required
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Difficulty *
                  </label>
                  <select
                    value={difficulty}
                    onChange={(e) => setDifficulty(e.target.value)}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg"
                    required
                  >
                    <option value="EASY">Easy</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="HARD">Hard</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Question Content *
                </label>
                <textarea
                  value={content}
                  onChange={(e) => setContent(e.target.value)}
                  rows={4}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg"
                  required
                />
              </div>

              {type === 'MULTIPLE_CHOICE' && (
                <>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Options *
                    </label>
                    {options.map((option, index) => (
                      <input
                        key={index}
                        type="text"
                        value={option}
                        onChange={(e) => {
                          const newOptions = [...options];
                          newOptions[index] = e.target.value;
                          setOptions(newOptions);
                        }}
                        placeholder={`Option ${index + 1}`}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg mb-2"
                        required
                      />
                    ))}
                  </div>

                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Correct Answer *
                      <span className="text-xs text-gray-500 ml-2">(Select one of the options above)</span>
                    </label>
                    <select
                      value={correctAnswer}
                      onChange={(e) => setCorrectAnswer(e.target.value)}
                      className={`w-full px-4 py-2 border rounded-lg ${
                        correctAnswer ? 'border-green-500 bg-green-50' : 'border-gray-300'
                      }`}
                      required
                    >
                      <option value="">Select correct answer</option>
                      {options.filter(opt => opt.trim() !== '').map((option, index) => (
                        <option key={index} value={option}>{option}</option>
                      ))}
                    </select>
                    {!correctAnswer && (
                      <p className="text-xs text-red-600 mt-1">⚠️ You must select a correct answer before submitting</p>
                    )}
                  </div>
                </>
              )}

              <div className="flex justify-end gap-4">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={loading}
                  className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:bg-gray-300"
                >
                  {loading ? 'Creating...' : 'Create Question'}
                </button>
              </div>
            </form>
          </div>
        )}

        <div className="bg-white rounded-lg shadow-md p-6">
          <h2 className="text-2xl font-bold text-gray-900 mb-6">
            Question Bank ({questions.length})
          </h2>

          {questions.length === 0 ? (
            <div className="text-center py-12 text-gray-500">
              No questions yet. Click "Add Question" to create one.
            </div>
          ) : (
            <div className="space-y-4">
              {questions.map((question) => (
                <div
                  key={question.id}
                  className="p-4 border border-gray-200 rounded-lg hover:border-gray-300"
                >
                  <div className="flex justify-between items-start">
                    <div className="flex-1">
                      <div className="flex items-center gap-2 mb-2">
                        <span className="px-2 py-1 text-xs font-medium bg-gray-100 text-gray-700 rounded">
                          {question.type}
                        </span>
                        <span className="px-2 py-1 text-xs font-medium bg-blue-100 text-blue-700 rounded">
                          {question.difficulty}
                        </span>
                        <span className="text-xs text-gray-500">{question.topic}</span>
                      </div>
                      <p className="text-gray-900 mb-2">{question.content}</p>
                      {question.options && (
                        <div className="text-sm text-gray-600">
                          <div className="font-medium mb-1">Options:</div>
                          <ul className="list-disc list-inside">
                            {question.options.map((opt, idx) => (
                              <li key={idx} className={opt === question.correctAnswer ? 'text-green-600 font-medium' : ''}>
                                {opt} {opt === question.correctAnswer && '✓'}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                    </div>
                    <button
                      onClick={() => handleDelete(question.id)}
                      className="ml-4 px-3 py-1 text-sm text-red-600 hover:bg-red-50 rounded"
                    >
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
