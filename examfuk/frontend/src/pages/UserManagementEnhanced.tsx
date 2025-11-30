import { useState, useEffect } from 'react';
import api from '../services/api';

interface User {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
  isActive: boolean;
}

interface UserPermissions {
  id: string;
  permissions: string[];
}

interface UserManagementEnhancedProps {
  onBack: () => void;
}

const PERMISSION_LABELS: Record<string, string> = {
  CREATE_QUESTIONS: 'Create Questions',
  EDIT_QUESTIONS: 'Edit Questions',
  DELETE_QUESTIONS: 'Delete Questions',
  VIEW_QUESTIONS: 'View Questions',
  CREATE_EXAMS: 'Create Exams',
  EDIT_EXAMS: 'Edit Exams',
  DELETE_EXAMS: 'Delete Exams',
  VIEW_ALL_EXAMS: 'View All Exams',
  ASSIGN_EXAMS: 'Assign Exams',
  VIEW_ASSIGNMENTS: 'View Assignments',
  VIEW_ALL_RESULTS: 'View All Results',
  VIEW_OWN_RESULTS: 'View Own Results',
  TAKE_EXAMS: 'Take Exams',
  MANAGE_USERS: 'Manage Users',
  CHANGE_ROLES: 'Change Roles',
  ACTIVATE_DEACTIVATE_USERS: 'Activate/Deactivate Users',
  VIEW_STATISTICS: 'View Statistics',
  MANAGE_SYSTEM_SETTINGS: 'Manage System Settings'
};

const PERMISSION_CATEGORIES = {
  'Questions': ['CREATE_QUESTIONS', 'EDIT_QUESTIONS', 'DELETE_QUESTIONS', 'VIEW_QUESTIONS'],
  'Exams': ['CREATE_EXAMS', 'EDIT_EXAMS', 'DELETE_EXAMS', 'VIEW_ALL_EXAMS'],
  'Assignments': ['ASSIGN_EXAMS', 'VIEW_ASSIGNMENTS'],
  'Results': ['VIEW_ALL_RESULTS', 'VIEW_OWN_RESULTS'],
  'Exam Taking': ['TAKE_EXAMS'],
  'User Management': ['MANAGE_USERS', 'CHANGE_ROLES', 'ACTIVATE_DEACTIVATE_USERS'],
  'System': ['VIEW_STATISTICS', 'MANAGE_SYSTEM_SETTINGS']
};

export const UserManagementEnhanced: React.FC<UserManagementEnhancedProps> = ({ onBack }) => {
  const [users, setUsers] = useState<User[]>([]);
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [userPermissions, setUserPermissions] = useState<UserPermissions | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      setLoading(true);
      const response = await api.get('/users');
      setUsers(response.data.content || []);
    } catch (err) {
      setError('Failed to load users');
    } finally {
      setLoading(false);
    }
  };

  const fetchUserPermissions = async (userId: string) => {
    try {
      const response = await api.get(`/permissions/user/${userId}`);
      setUserPermissions(response.data);
    } catch (err) {
      setError('Failed to load user permissions');
    }
  };

  const handleSelectUser = (user: User) => {
    setSelectedUser(user);
    fetchUserPermissions(user.id);
  };

  const handleTogglePermission = async (permission: string) => {
    if (!selectedUser || !userPermissions) return;

    try {
      setError('');
      const hasPermission = userPermissions.permissions.includes(permission);
      
      if (hasPermission) {
        await api.post(`/permissions/user/${selectedUser.id}/remove`, { permission });
      } else {
        await api.post(`/permissions/user/${selectedUser.id}/add`, { permission });
      }
      
      fetchUserPermissions(selectedUser.id);
      setSuccessMessage('Permission updated successfully');
      setTimeout(() => setSuccessMessage(''), 2000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update permission');
    }
  };

  const handleResetPermissions = async () => {
    if (!selectedUser) return;
    
    if (!confirm('Reset permissions to default for this user?')) return;

    try {
      await api.post(`/permissions/user/${selectedUser.id}/reset`);
      fetchUserPermissions(selectedUser.id);
      setSuccessMessage('Permissions reset to default');
      setTimeout(() => setSuccessMessage(''), 2000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to reset permissions');
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="container mx-auto px-4 max-w-7xl">
        <div className="mb-6 flex justify-between items-center">
          <button
            onClick={onBack}
            className="text-blue-600 hover:text-blue-800 flex items-center"
          >
            ← Back to Dashboard
          </button>
        </div>

        <div className="bg-white rounded-lg shadow-md p-6 mb-6">
          <h1 className="text-3xl font-bold text-gray-900 mb-6">Advanced User Management</h1>

          {error && (
            <div className="mb-4 p-4 bg-red-50 border border-red-200 text-red-700 rounded">
              {error}
            </div>
          )}

          {successMessage && (
            <div className="mb-4 p-4 bg-green-50 border border-green-200 text-green-700 rounded">
              {successMessage}
            </div>
          )}

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* User List */}
            <div className="lg:col-span-1">
              <h2 className="text-xl font-semibold mb-4">Users</h2>
              <div className="space-y-2 max-h-96 overflow-y-auto">
                {users.map((user) => (
                  <button
                    key={user.id}
                    onClick={() => handleSelectUser(user)}
                    className={`w-full text-left p-4 rounded-lg border-2 transition-colors ${
                      selectedUser?.id === user.id
                        ? 'border-blue-500 bg-blue-50'
                        : 'border-gray-200 hover:border-gray-300'
                    }`}
                  >
                    <div className="font-semibold">{user.firstName} {user.lastName}</div>
                    <div className="text-sm text-gray-600">{user.email}</div>
                    <div className="flex items-center gap-2 mt-2">
                      <span className="text-xs px-2 py-1 bg-gray-100 rounded">{user.role}</span>
                      <span className={`text-xs px-2 py-1 rounded ${
                        user.isActive ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                      }`}>
                        {user.isActive ? 'Active' : 'Inactive'}
                      </span>
                    </div>
                  </button>
                ))}
              </div>
            </div>

            {/* Permission Controls */}
            <div className="lg:col-span-2">
              {selectedUser ? (
                <div>
                  <div className="flex justify-between items-center mb-4">
                    <h2 className="text-xl font-semibold">
                      Permissions for {selectedUser.firstName} {selectedUser.lastName}
                    </h2>
                    <button
                      onClick={handleResetPermissions}
                      className="px-4 py-2 text-sm bg-gray-100 text-gray-700 rounded hover:bg-gray-200"
                    >
                      Reset to Default
                    </button>
                  </div>

                  {userPermissions && (
                    <div className="space-y-6">
                      {Object.entries(PERMISSION_CATEGORIES).map(([category, permissions]) => (
                        <div key={category} className="border border-gray-200 rounded-lg p-4">
                          <h3 className="font-semibold text-gray-900 mb-3">{category}</h3>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                            {permissions.map((permission) => (
                              <label
                                key={permission}
                                className="flex items-center space-x-3 cursor-pointer hover:bg-gray-50 p-2 rounded"
                              >
                                <input
                                  type="checkbox"
                                  checked={userPermissions.permissions.includes(permission)}
                                  onChange={() => handleTogglePermission(permission)}
                                  className="w-4 h-4 text-blue-600 rounded focus:ring-blue-500"
                                />
                                <span className="text-sm text-gray-700">
                                  {PERMISSION_LABELS[permission]}
                                </span>
                              </label>
                            ))}
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              ) : (
                <div className="flex items-center justify-center h-full text-gray-500">
                  Select a user to manage their permissions
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
          <h3 className="font-semibold text-blue-900 mb-2">ℹ️ Permission Management</h3>
          <p className="text-sm text-blue-800">
            Customize individual permissions for each user. Changes take effect immediately.
            Use "Reset to Default" to restore role-based permissions.
          </p>
        </div>
      </div>
    </div>
  );
};

export default UserManagementEnhanced;
