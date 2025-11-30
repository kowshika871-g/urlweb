import { useState, useEffect } from 'react';
import { Login } from './pages/Login';
import { SignUp } from './pages/SignUp';
import { Dashboard } from './pages/Dashboard';
import { ExamBuilder } from './pages/ExamBuilder';
import { ExamInterface } from './pages/ExamInterface';
import { QuestionManager } from './pages/QuestionManager';
import { UserManagement } from './pages/UserManagement';
import { UserManagementEnhanced } from './pages/UserManagementEnhanced';
import { AvailableExams } from './pages/AvailableExams';
import { ExamList } from './pages/ExamList';
import { Results } from './pages/Results';
import { ResultDetails } from './pages/ResultDetails';
import { VerifyEmail } from './pages/VerifyEmail';

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState('dashboard');
  const [showSignUp, setShowSignUp] = useState(false);
  const [selectedExamId, setSelectedExamId] = useState<string | null>(null);
  const [selectedResultId, setSelectedResultId] = useState<string | null>(null);
  const [appError, setAppError] = useState<string | null>(null);

  useEffect(() => {
    try {
      // Check if this is a verification link
      const urlParams = new URLSearchParams(window.location.search);
      const verificationToken = urlParams.get('token');
      
      if (verificationToken) {
        setCurrentPage('verify-email');
        setSelectedResultId(verificationToken); // Reuse this state for token
        setIsLoading(false);
        return;
      }
      
      const token = localStorage.getItem('token');
      setIsAuthenticated(!!token);
      setIsLoading(false);
    } catch (error) {
      console.error('Error initializing app:', error);
      setAppError('Failed to initialize application');
      setIsLoading(false);
    }
  }, []);

  const handleLoginSuccess = () => {
    setIsAuthenticated(true);
    setShowSignUp(false);
    setCurrentPage('dashboard');
  };

  const handleSignUpSuccess = () => {
    setIsAuthenticated(true);
    setShowSignUp(false);
    setCurrentPage('dashboard');
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setIsAuthenticated(false);
    setShowSignUp(false);
    setCurrentPage('dashboard');
  };

  const handleNavigate = (page: string, examId?: string, resultId?: string) => {
    setCurrentPage(page);
    if (examId) {
      setSelectedExamId(examId);
    }
    if (resultId) {
      setSelectedResultId(resultId);
    }
  };

  if (appError) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="text-red-600 text-xl mb-4">{appError}</div>
          <button
            onClick={() => window.location.reload()}
            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
          >
            Reload Page
          </button>
        </div>
      </div>
    );
  }

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-gray-600">Loading...</div>
      </div>
    );
  }

  // Handle email verification page
  if (currentPage === 'verify-email' && selectedResultId) {
    return (
      <VerifyEmail 
        token={selectedResultId}
        onBackToLogin={() => {
          setCurrentPage('dashboard');
          setSelectedResultId(null);
          setShowSignUp(false);
          window.history.replaceState({}, '', '/');
        }}
      />
    );
  }

  if (!isAuthenticated) {
    if (showSignUp) {
      return (
        <SignUp 
          onSignUpSuccess={handleSignUpSuccess}
          onBackToLogin={() => setShowSignUp(false)}
        />
      );
    }
    return (
      <Login 
        onLoginSuccess={handleLoginSuccess}
        onShowSignUp={() => setShowSignUp(true)}
      />
    );
  }

  // Render different pages based on currentPage
  try {
    // Get user role to determine which exam page to show
    const userData = localStorage.getItem('user');
    const user = userData ? JSON.parse(userData) : null;
    
    switch (currentPage) {
      case 'questions':
        return <QuestionManager onBack={() => handleNavigate('dashboard')} />;
      
      case 'create-exam':
        return <ExamBuilder onBack={() => handleNavigate('dashboard')} />;
      
      case 'exams':
        // Show different pages based on user role
        if (user?.role === 'CANDIDATE') {
          return <AvailableExams 
            onBack={() => handleNavigate('dashboard')} 
            onTakeExam={(examId) => handleNavigate('take-exam', examId)}
          />;
        } else {
          // Admin/Recruiter sees exam management page
          return <ExamList 
            onBack={() => handleNavigate('dashboard')}
          />;
        }
      
      case 'take-exam':
        return selectedExamId ? (
          <ExamInterface 
            examId={selectedExamId} 
            onComplete={(resultId) => {
              if (resultId) {
                handleNavigate('result-details', undefined, resultId);
              } else {
                handleNavigate('dashboard');
              }
            }} 
          />
        ) : (
          <Dashboard onLogout={handleLogout} onNavigate={handleNavigate} />
        );
      
      case 'users':
        return <UserManagement onBack={() => handleNavigate('dashboard')} />;
      
      case 'permissions':
        return <UserManagementEnhanced onBack={() => handleNavigate('dashboard')} />;
      
      case 'results':
        return <Results 
          onBack={() => handleNavigate('dashboard')} 
          onViewDetails={(resultId) => handleNavigate('result-details', undefined, resultId)}
        />;
      
      case 'result-details':
        return selectedResultId ? (
          <ResultDetails 
            resultId={selectedResultId} 
            onBack={() => handleNavigate('results')} 
          />
        ) : (
          <Dashboard onLogout={handleLogout} onNavigate={handleNavigate} />
        );
      
      case 'dashboard':
      default:
        return <Dashboard onLogout={handleLogout} onNavigate={handleNavigate} />;
    }
  } catch (error) {
    console.error('Error rendering page:', error);
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-red-600">Error loading page. Check console for details.</div>
      </div>
    );
  }
}

export default App;