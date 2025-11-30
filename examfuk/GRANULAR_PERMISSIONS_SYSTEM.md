# Granular Permissions System

## Overview
Implemented a fine-grained permission system that allows admins to control individual permissions for each user, going beyond simple role-based access control.

## Features

### 1. Individual Permission Control
Admins can now toggle specific permissions for each user:

#### Question Permissions
- **CREATE_QUESTIONS**: Create new questions
- **EDIT_QUESTIONS**: Modify existing questions
- **DELETE_QUESTIONS**: Remove questions
- **VIEW_QUESTIONS**: View question bank

#### Exam Permissions
- **CREATE_EXAMS**: Create new exams
- **EDIT_EXAMS**: Modify existing exams
- **DELETE_EXAMS**: Remove exams
- **VIEW_ALL_EXAMS**: View all exams in system

#### Assignment Permissions
- **ASSIGN_EXAMS**: Assign exams to candidates
- **VIEW_ASSIGNMENTS**: View exam assignments

#### Result Permissions
- **VIEW_ALL_RESULTS**: View all user results
- **VIEW_OWN_RESULTS**: View own results only

#### Exam Taking Permissions
- **TAKE_EXAMS**: Take assigned exams

#### User Management Permissions
- **MANAGE_USERS**: Manage user accounts
- **CHANGE_ROLES**: Change user roles
- **ACTIVATE_DEACTIVATE_USERS**: Enable/disable users

#### System Permissions
- **VIEW_STATISTICS**: View system statistics
- **MANAGE_SYSTEM_SETTINGS**: Manage system configuration

### 2. Default Role Permissions

**CANDIDATE (Default)**
- TAKE_EXAMS
- VIEW_OWN_RESULTS
- VIEW_ASSIGNMENTS

**RECRUITER (Default)**
- All question permissions
- All exam permissions
- All assignment permissions
- VIEW_ALL_RESULTS
- VIEW_STATISTICS

**ADMIN (Default)**
- All permissions

### 3. Custom Permission Management
Admins can:
- Add/remove individual permissions
- Reset to default role permissions
- Create custom permission sets
- Override role-based permissions

## Backend Implementation

### New Entities

#### Permission Enum
```java
public enum Permission {
    CREATE_QUESTIONS,
    EDIT_QUESTIONS,
    DELETE_QUESTIONS,
    // ... etc
}
```

#### UserPermissions Entity
```java
@Entity
public class UserPermissions {
    @Id
    private UUID id;
    
    @OneToOne
    private User user;
    
    @ElementCollection
    private Set<Permission> permissions;
}
```

### New Services

#### PermissionService
- `getUserPermissions(UUID userId)`: Get user's permissions
- `updatePermissions(UUID userId, Set<Permission> permissions)`: Update all permissions
- `addPermission(UUID userId, Permission permission)`: Add single permission
- `removePermission(UUID userId, Permission permission)`: Remove single permission
- `resetToDefaultPermissions(UUID userId)`: Reset to role defaults
- `hasPermission(UUID userId, Permission permission)`: Check if user has permission

### New API Endpoints

```
GET    /api/permissions/user/{userId}           - Get user permissions
PUT    /api/permissions/user/{userId}           - Update all permissions
POST   /api/permissions/user/{userId}/add       - Add permission
POST   /api/permissions/user/{userId}/remove    - Remove permission
POST   /api/permissions/user/{userId}/reset     - Reset to defaults
```

All endpoints require ADMIN role.

## Frontend Implementation

### Enhanced User Management Page

**Location**: `frontend/src/pages/UserManagementEnhanced.tsx`

**Features**:
1. **User List** (Left Panel)
   - Shows all users with role and status
   - Click to select user

2. **Permission Controls** (Right Panel)
   - Organized by category
   - Checkbox for each permission
   - Real-time updates
   - Reset to default button

3. **Visual Feedback**
   - Selected user highlighted
   - Permission categories grouped
   - Success/error messages
   - Active/inactive status badges

### Dashboard Integration

Added new "Manage Permissions" button for admins:
- Icon: 🔐
- Navigates to enhanced permission management
- Separate from basic user management

## Database Schema

### user_permissions Table
```sql
CREATE TABLE user_permissions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### user_permission_list Table
```sql
CREATE TABLE user_permission_list (
    user_permissions_id UUID NOT NULL,
    permission VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_permissions_id) REFERENCES user_permissions(id),
    PRIMARY KEY (user_permissions_id, permission)
);
```

## Usage Examples

### Example 1: Restrict Recruiter
A recruiter who should only view questions but not create them:

1. Navigate to "Manage Permissions"
2. Select the recruiter
3. Uncheck "Create Questions"
4. Keep "View Questions" checked

### Example 2: Power Candidate
A candidate who can also view all results (for training purposes):

1. Navigate to "Manage Permissions"
2. Select the candidate
3. Check "View All Results"
4. Keep default candidate permissions

### Example 3: Limited Recruiter
A recruiter who can create exams but not delete them:

1. Navigate to "Manage Permissions"
2. Select the recruiter
3. Uncheck "Delete Exams"
4. Keep other exam permissions

## Security Considerations

1. **Admin Only**: Only admins can modify permissions
2. **Immediate Effect**: Permission changes take effect immediately
3. **Audit Trail**: All permission changes are logged
4. **Default Safety**: Reset to defaults available if misconfigured
5. **Role Override**: Custom permissions override role defaults

## Benefits

1. **Flexibility**: Fine-grained control over user capabilities
2. **Security**: Principle of least privilege
3. **Customization**: Tailor permissions to specific needs
4. **Scalability**: Easy to add new permissions
5. **User-Friendly**: Visual interface for permission management

## Future Enhancements

- Permission groups/templates
- Bulk permission updates
- Permission change history
- Time-based permissions
- Permission inheritance
- Custom permission creation

## Testing

### Test Permission Management:
1. Login as admin@examportal.com
2. Navigate to Dashboard → "Manage Permissions"
3. Select a user
4. Toggle various permissions
5. Verify changes take effect immediately

### Test Permission Enforcement:
1. Login as a user with restricted permissions
2. Verify restricted features are hidden/disabled
3. Attempt to access restricted endpoints (should fail)

## Migration

Existing users will automatically get default permissions based on their role when they first access the system after this update.

