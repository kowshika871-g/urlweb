import React, { useState } from 'react';
import { authService } from '../services/api';

interface LoginProps {
  onLoginSuccess: () => void;
  onShowSignUp: () => void;
}

type UserRole = 'CANDIDATE' | 'RECRUITER' | 'ADMIN';

interface RoleOption {
  role: UserRole;
  title: string;
  description: string;
  icon: string;
  color: string;
  demoEmail: string;
  demoPassword: string;
}

const roleOptions: RoleOption[] = [
  {
    role: 'CANDIDATE',
    title: 'Participant',
    description: 'Take exams and view results',
    icon: '👤',
    color: 'blue',
    demoEmail: 'candidate@examportal.com',
    demoPassword: 'candidate123'
  },
  {
    role: 'RECRUITER',
    title: 'Conductor',
    description: 'Create and manage exams',
    icon: '👨‍💼',
    color: 'green',
    demoEmail: 'recruiter@examportal.com',
    demoPassword: 'recruiter123'
  },
  {
    role: 'ADMIN',
    title: 'Admin',
    description: 'System administration',
    icon: '⚙️',
    color: 'purple',
    demoEmail: 'admin@examportal.com',
    demoPassword: 'admin123'
  }
];

export const Login: React.FC<LoginProps> = ({ onLoginSuccess, onShowSignUp }) => {
  const [selectedRole, setSelectedRole] = useState<UserRole | null>(null);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleRoleSelect = (roleOption: RoleOption) => {
    setSelectedRole(roleOption.role);
    setEmail(roleOption.demoEmail);
    setPassword(roleOption.demoPassword);
    setError('');
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await authService.login(email, password);
      localStorage.setItem('token', response.accessToken);
      localStorage.setItem('user', JSON.stringify(response.user));
      onLoginSuccess();
    } catch (err: any) {
      if (err.response?.status === 403) {
        setError('Please verify your email before logging in. Check your inbox for the verification link.');
      } else {
        setError(err.response?.data?.message || 'Login failed. Please check your credentials.');
      }
    } finally {
      setLoading(false);
    }
  };

  const getColorClasses = (color: string) => {
    // Unified design - same color for all roles
    return 'border-blue-500 bg-blue-50 hover:bg-blue-100';
  };

  const getButtonColor = (color: string) => {
    // Unified design - same button color for all roles
    return 'bg-blue-600 hover:bg-blue-700 focus:ring-blue-500';
  };

  if (!selectedRole) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 flex items-center justify-center px-4">
        <div className="max-w-4xl w-full space-y-8">
          <div className="text-center">
            <h1 className="text-5xl font-bold text-gray-900 mb-3">
              IT Interview Exam Portal
            </h1>
            <p className="text-xl text-gray-600">Select your role to continue</p>
          </div>

          <div className="grid md:grid-cols-3 gap-6">
            {roleOptions.map((option) => (
              <button
                key={option.role}
                onClick={() => handleRoleSelect(option)}
                className={`bg-white border-2 rounded-xl p-8 transition-all transform hover:scale-105 hover:shadow-xl ${getColorClasses(option.color)}`}
              >
                <div className="text-6xl mb-4">{option.icon}</div>
                <h2 className="text-2xl font-bold text-gray-900 mb-2">
                  {option.title}
                </h2>
                <p className="text-gray-600 mb-4">{option.description}</p>
                <div className="text-sm text-gray-500 font-mono">
                  Demo Login Available
                </div>
              </button>
            ))}
          </div>
        </div>
      </div>
    );
  }

  const currentRole = roleOptions.find(r => r.role === selectedRole)!;

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 flex items-center justify-center px-4">
      <div className="max-w-md w-full space-y-8">
        <div className="text-center">
          <button
            onClick={() => {
              setSelectedRole(null);
              setEmail('');
              setPassword('');
              setError('');
            }}
            className="text-sm text-gray-600 hover:text-gray-900 mb-4 inline-flex items-center"
          >
            ← Back to role selection
          </button>
          <div className="text-5xl mb-3">{currentRole.icon}</div>
          <h1 className="text-4xl font-bold text-gray-900 mb-2">
            {currentRole.title} Login
          </h1>
          <p className="text-gray-600">{currentRole.description}</p>
        </div>

        <div className="bg-white shadow-xl rounded-xl p-8">
          <form onSubmit={handleSubmit} className="space-y-6">
            {error && (
              <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
                {error}
              </div>
            )}

            <div>
              <label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-2">
                Email Address
              </label>
              <input
                id="email"
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="you@example.com"
              />
            </div>

            <div>
              <label htmlFor="password" className="block text-sm font-medium text-gray-700 mb-2">
                Password
              </label>
              <input
                id="password"
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="••••••••"
              />
            </div>

            <button
              type="submit"
              disabled={loading}
              className={`w-full text-white py-3 px-4 rounded-lg focus:outline-none focus:ring-2 disabled:opacity-50 transition-colors ${getButtonColor(currentRole.color)}`}
            >
              {loading ? 'Signing in...' : 'Sign In'}
            </button>
          </form>

          <div className="mt-6 p-4 bg-gray-50 rounded-lg">
            <p className="text-sm text-gray-600 text-center mb-2">Demo credentials:</p>
            <p className="font-mono text-xs text-center text-gray-700">
              {currentRole.demoEmail}
            </p>
            <p className="font-mono text-xs text-center text-gray-700">
              {currentRole.demoPassword}
            </p>
          </div>

          <div className="mt-6 text-center">
            <p className="text-sm text-gray-600">
              Don't have an account?{' '}
              <button
                type="button"
                onClick={onShowSignUp}
                className="text-blue-600 hover:text-blue-800 font-semibold"
              >
                Sign Up
              </button>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};
