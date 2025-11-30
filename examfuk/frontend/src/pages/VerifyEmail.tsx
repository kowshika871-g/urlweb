import { useState, useEffect, useRef } from 'react';
import api from '../services/api';

interface VerifyEmailProps {
  token: string;
  onBackToLogin: () => void;
}

export const VerifyEmail: React.FC<VerifyEmailProps> = ({ token, onBackToLogin }) => {
  const [status, setStatus] = useState<'verifying' | 'success' | 'error'>('verifying');
  const [message, setMessage] = useState('');
  const hasVerifiedRef = useRef(false);

  useEffect(() => {
    if (!token) {
      setStatus('error');
      setMessage('Invalid verification link. No token provided.');
      return;
    }

    // Prevent duplicate API calls using ref (survives StrictMode double renders)
    if (hasVerifiedRef.current) {
      return;
    }

    hasVerifiedRef.current = true;
    verifyEmail(token);
  }, [token]);

  const verifyEmail = async (token: string) => {
    try {
      const response = await api.get(`/auth/verify-email?token=${token}`);
      console.log('Verification response:', response.data);
      setStatus('success');
      setMessage(response.data.message || 'Email verified successfully! You can now log in.');
    } catch (err: any) {
      console.error('Verification error:', err);
      // Check if it's already verified
      if (err.response?.data?.message?.includes('already verified')) {
        setStatus('success');
        setMessage(err.response.data.message);
      } else {
        setStatus('error');
        setMessage(err.response?.data?.error || err.response?.data?.message || 'Verification failed. The link may be invalid or expired.');
      }
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 flex items-center justify-center px-4">
      <div className="max-w-md w-full">
        <div className="bg-white shadow-xl rounded-xl p-8 text-center">
          {status === 'verifying' && (
            <>
              <div className="text-6xl mb-4 animate-spin">⏳</div>
              <h2 className="text-2xl font-bold text-gray-900 mb-4">
                Verifying Your Email
              </h2>
              <p className="text-gray-600">
                Please wait while we verify your email address...
              </p>
            </>
          )}

          {status === 'success' && (
            <>
              <div className="text-6xl mb-4">✅</div>
              <h2 className="text-2xl font-bold text-green-600 mb-4">
                Email Verified!
              </h2>
              <p className="text-gray-700 mb-6">
                {message}
              </p>
              <button
                onClick={onBackToLogin}
                className="w-full bg-blue-600 hover:bg-blue-700 text-white py-3 px-4 rounded-lg transition-colors"
              >
                Go to Login
              </button>
            </>
          )}

          {status === 'error' && (
            <>
              <div className="text-6xl mb-4">❌</div>
              <h2 className="text-2xl font-bold text-red-600 mb-4">
                Verification Failed
              </h2>
              <p className="text-gray-700 mb-6">
                {message}
              </p>
              <button
                onClick={onBackToLogin}
                className="w-full bg-blue-600 hover:bg-blue-700 text-white py-3 px-4 rounded-lg transition-colors"
              >
                Back to Login
              </button>
            </>
          )}
        </div>
      </div>
    </div>
  );
};
