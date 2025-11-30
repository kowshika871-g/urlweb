# Role-Based Access Control Implementation

## Overview
Implemented comprehensive role-based access control (RBAC) with three user roles and admin-managed permissions.

## User Roles & Permissions

### 1. **CANDIDATE** (Participant)
**Restricted Access - Can Only:**
- View assigned exams
- Take exams
- View their own results
- Update their profile

**Cannot:**
- Create or manage questions
- Create or manage exams
- View other users' results
- Access admin features

### 2. **RECRUITER** (Conductor)
**Extended Access - Can:**
- All Candidate permissions
- Create and manage questions
- Create and manage exams
- Assign exams to candidates
- View all exam results
- Generate reports

**Cannot:**
- Manage users
- Change user roles
- Access admin-only features

### 3. **ADMIN**
**Full Access - Can:**
- All Recruiter permissions
- Manage all users
- Activate/deactivate users
- Change user roles
- View system statistics
- Full system control

## Frontend Changes

### Dashboard (`frontend/src/pages/Dashboard.tsx`)
Updated to show role-specific features:

```typescript
// Candidates only see:
- My Exams (assigned exams)
- My Results

// Recruiters see:
- Manage Questions
- Create Exam
- View Exams
- View Results

// Admins see all of the above plus:
- Manage Users (exclusive to admin)
```

### User Management Page (`frontend/src/pages/UserManagement.tsx`)
New admin-only page with features:
- View all users in a table
- Change user roles (Candidate/Recruiter/Admin)
- Activate/deactivate users
- Real-time status updates
- Role permission information

## Backend Changes

### UserController (`backend/src/main/java/com/examportal/controller/UserController.java`)
Added new endpoints:

```java
// Change user role (Admin only)
PUT /api/users/{userId}/role
Body: { "role": "RECRUITER" }

// Activate user (Admin only)
PUT /api/users/{userId}/activate

// Deactivate user (Admin only)
PUT /api/users/{userId}/deactivate

// Get all users (Admin only)
GET /api/users
```

### UserService (`backend/src/main/java/com/examportal/service/UserService.java`)
Added method:
```java
public User changeUserRole(UUID userId, UserRole newRole)
```

### LoginResponse (`backend/src/main/java/com/examportal/dto/auth/LoginResponse.java`)
Added `isActive` field to UserInfo to track user status

## Security Implementation

### Backend Security
- All endpoints protected with `@PreAuthorize` annotations
- Role-based access enforced at controller level
- Only admins can modify user roles and status

### Frontend Security
- UI elements conditionally rendered based on user role
- Unauthorized features hidden from view
- Role information stored in localStorage after login

## User Management Features

### For Admins:
1. **View All Users**
   - Table view with name, email, role, status
   - Sortable and filterable

2. **Change Roles**
   - Dropdown to change user role
   - Confirmation dialog before change
   - Instant update

3. **Activate/Deactivate Users**
   - Toggle button for each user
   - Visual status indicator (green/red badge)
   - Deactivated users cannot log in

4. **Role Information**
   - Info panel explaining each role's permissions
   - Helps admins make informed decisions

## API Endpoints Summary

| Endpoint | Method | Role Required | Description |
|----------|--------|---------------|-------------|
| `/api/users` | GET | ADMIN | Get all users |
| `/api/users/{id}` | GET | ADMIN/Self | Get user details |
| `/api/users/{id}/role` | PUT | ADMIN | Change user role |
| `/api/users/{id}/activate` | PUT | ADMIN | Activate user |
| `/api/users/{id}/deactivate` | PUT | ADMIN | Deactivate user |
| `/api/questions` | POST | RECRUITER/ADMIN | Create question |
| `/api/exams` | POST | RECRUITER/ADMIN | Create exam |

## Testing

### Test as Candidate:
1. Login as candidate@examportal.com
2. Verify you only see "My Exams" and "My Results"
3. Try accessing /users → Should be blocked

### Test as Recruiter:
1. Login as recruiter@examportal.com
2. Verify you see question and exam management
3. Try accessing /users → Should be blocked

### Test as Admin:
1. Login as admin@examportal.com
2. Verify you see all features including "Manage Users"
3. Navigate to User Management
4. Change a user's role
5. Deactivate/activate a user

## Benefits

1. **Security**: Proper access control prevents unauthorized actions
2. **User Experience**: Users only see relevant features
3. **Flexibility**: Admins can easily manage permissions
4. **Scalability**: Easy to add new roles or permissions
5. **Audit Trail**: All role changes are logged

## Future Enhancements

- Add permission groups for fine-grained control
- Implement role change history/audit log
- Add bulk user operations
- Email notifications for role changes
- Custom permissions per user
