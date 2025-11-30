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

interface ExamBuilderProps {
  onBack: () => void;
}

export const ExamBuilder: React.FC<ExamBuilderProps> = ({ onBack }) => {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [duration, setDuration] = useState(60);
  const [passingScore, setPassingScore] = useState(70);
  const [questions, setQuestions] = useState<Question[]>([]);
  const [selectedQuestions, setSelectedQuestions] = useState<Set<string>>(new Set());
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [importFile, setImportFile] = useState<File | null>(null);
  const [importMode, setImportMode] = useState(false);

  useEffect(() => {
    fetchQuestions();
  }, []);

  const fetchQuestions = async () => {
    try {
      const response = await api.get('/questions');
      setQuestions(response.data.content || []);
    } catch (err: any) {
      setError('Failed to load questions');
    }
  };

  const toggleQuestion = (questionId: string) => {
    const newSelected = new Set(selectedQuestions);
    if (newSelected.has(questionId)) {
      newSelected.delete(questionId);
    } else {
      newSelected.add(questionId);
    }
    setSelectedQuestions(newSelected);
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      const file = e.target.files[0];
      const validExtensions = ['.txt', '.csv', '.json'];
      const fileExtension = file.name.substring(file.name.lastIndexOf('.')).toLowerCase();
      
      if (!validExtensions.includes(fileExtension)) {
        setError('Invalid file type. Please upload a .txt, .csv, or .json file');
        setImportFile(null);
        return;
      }
      
      setImportFile(file);
      setError('');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');

    // Validate: either import file or selected questions
    if (!importMode && selectedQuestions.size === 0) {
      setError('Please select at least one question or import from file');
      setLoading(false);
      return;
    }

    if (importMode && !importFile) {
      setError('Please select a file to import');
      setLoading(false);
      return;
    }

    try {
      // Step 1: Create the exam
      const examData = {
        title,
        description,
        duration,
        passingScore,
        isActive: true
      };

      const examResponse = await api.post('/exams', examData);
      const examId = examResponse.data.id;

      // Step 2: Add questions based on mode
      if (importMode && importFile) {
        // Import questions from file
        const formData = new FormData();
        formData.append('file', importFile);

        await api.post(`/exams/${examId}/questions/import`, formData, {
          headers: {
            'Content-Type': 'multipart/form-data',
          },
        });
      } else {
        // Add manually selected questions
        const questionPromises = Array.from(selectedQuestions).map((questionId, index) => {
          return api.post(`/exams/${examId}/questions`, {
            questionId,
            orderNum: index + 1,
            points: 10
          });
        });

        await Promise.all(questionPromises);
      }

      setSuccess('Exam created successfully!');
      setTimeout(() => {
        onBack();
      }, 2000);
    } catch (err: any) {
      setError(err.response?.data?.error || err.response?.data?.message || 'Failed to create exam');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="container mx-auto px-4 max-w-4xl">
        <div className="mb-6">
          <button
            onClick={onBack}
            className="text-blue-600 hover:text-blue-800 flex items-center"
          >
            ← Back to Dashboard
          </button>
        </div>

        <div className="bg-white rounded-lg shadow-md p-6">
          <h2 className="text-2xl font-bold text-gray-900 mb-6">Create New Exam</h2>

          {error && (
            <div className="mb-4 p-4 bg-red-50 border border-red-200 text-red-700 rounded">
              {error}
            </div>
          )}

          {success && (
            <div className="mb-4 p-4 bg-green-50 border border-green-200 text-green-700 rounded">
              {success}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="space-y-4 mb-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Exam Title *
                </label>
                <input
                  type="text"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  required
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Description
                </label>
                <textarea
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  rows={3}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Duration (minutes) *
                  </label>
                  <input
                    type="number"
                    value={duration}
                    onChange={(e) => setDuration(parseInt(e.target.value))}
                    min="15"
                    max="180"
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    required
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Passing Score (%) *
                  </label>
                  <input
                    type="number"
                    value={passingScore}
                    onChange={(e) => setPassingScore(parseInt(e.target.value))}
                    min="0"
                    max="100"
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    required
                  />
                </div>
              </div>
            </div>

            <div className="mb-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">
                Add Questions to Exam
              </h3>

              {/* Toggle between manual selection and file import */}
              <div className="flex gap-4 mb-4">
                <button
                  type="button"
                  onClick={() => {
                    setImportMode(false);
                    setImportFile(null);
                  }}
                  className={`flex-1 px-4 py-3 rounded-lg border-2 transition-colors ${
                    !importMode
                      ? 'border-blue-500 bg-blue-50 text-blue-700'
                      : 'border-gray-200 hover:border-gray-300'
                  }`}
                >
                  <div className="text-center">
                    <div className="text-2xl mb-1">✓</div>
                    <div className="font-semibold">Select from Question Bank</div>
                    <div className="text-xs mt-1">Choose existing questions</div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setImportMode(true);
                    setSelectedQuestions(new Set());
                  }}
                  className={`flex-1 px-4 py-3 rounded-lg border-2 transition-colors ${
                    importMode
                      ? 'border-green-500 bg-green-50 text-green-700'
                      : 'border-gray-200 hover:border-gray-300'
                  }`}
                >
                  <div className="text-center">
                    <div className="text-2xl mb-1">📤</div>
                    <div className="font-semibold">Import from File</div>
                    <div className="text-xs mt-1">Upload TXT, CSV, or JSON</div>
                  </div>
                </button>
              </div>

              {/* Manual Selection Mode */}
              {!importMode && (
                <div>
                  <p className="text-sm text-gray-600 mb-3">
                    Select questions from the question bank ({selectedQuestions.size} selected)
                  </p>
                  {questions.length === 0 ? (
                    <div className="text-center py-8 text-gray-500 border-2 border-dashed border-gray-300 rounded-lg">
                      No questions available. Please create questions first or use import mode.
                    </div>
                  ) : (
                    <div className="space-y-3 max-h-96 overflow-y-auto border rounded-lg p-3">
                      {questions.map((question) => (
                        <div
                          key={question.id}
                          className={`p-4 border rounded-lg cursor-pointer transition-colors ${
                            selectedQuestions.has(question.id)
                              ? 'border-blue-500 bg-blue-50'
                              : 'border-gray-200 hover:border-gray-300'
                          }`}
                          onClick={() => toggleQuestion(question.id)}
                        >
                          <div className="flex items-start justify-between">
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
                              <p className="text-sm text-gray-900">{question.content}</p>
                            </div>
                            <input
                              type="checkbox"
                              checked={selectedQuestions.has(question.id)}
                              onChange={() => {}}
                              className="ml-4 h-5 w-5 text-blue-600"
                            />
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* File Import Mode */}
              {importMode && (
                <div>
                  <p className="text-sm text-gray-600 mb-3">
                    Upload a file containing questions (TXT, CSV, or JSON format)
                  </p>
                  <div className="border-2 border-dashed border-gray-300 rounded-lg p-6">
                    <input
                      type="file"
                      accept=".txt,.csv,.json"
                      onChange={handleFileChange}
                      className="hidden"
                      id="file-upload"
                    />
                    
                    {!importFile ? (
                      <label
                        htmlFor="file-upload"
                        className="cursor-pointer flex flex-col items-center"
                      >
                        <div className="text-4xl mb-2">📄</div>
                        <div className="text-blue-600 hover:text-blue-700 font-medium mb-1">
                          Click to upload file
                        </div>
                        <div className="text-xs text-gray-500">
                          Supported: .txt, .csv, .json
                        </div>
                      </label>
                    ) : (
                      <div className="text-center">
                        <div className="text-4xl mb-2">✓</div>
                        <div className="font-semibold text-gray-900 mb-1">{importFile.name}</div>
                        <div className="text-sm text-gray-500 mb-3">
                          {(importFile.size / 1024).toFixed(2)} KB
                        </div>
                        <label
                          htmlFor="file-upload"
                          className="text-sm text-blue-600 hover:text-blue-700 cursor-pointer"
                        >
                          Change file
                        </label>
                      </div>
                    )}
                  </div>

                  <div className="mt-3 p-3 bg-blue-50 border border-blue-200 rounded text-sm text-blue-800">
                    <strong>Tip:</strong> See example files in the project folder for the correct format
                  </div>
                </div>
              )}
            </div>

            <div className="flex justify-end gap-4">
              <button
                type="button"
                onClick={onBack}
                className="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={loading || (!importMode && selectedQuestions.size === 0) || (importMode && !importFile)}
                className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                {loading ? 'Creating Exam...' : 'Create Exam'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};
