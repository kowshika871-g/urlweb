# Sign Up Functionality Implementation

## Overview
Added complete user registration functionality to the IT Interview Exam Portal.

## Backend Changes

### 1. RegisterRequest DTO (`backend/src/main/java/com/examportal/dto/auth/RegisterRequest.java`)
- New DTO for registration requests
- Fields: email, password, firstName, lastName, role
- Validation: email format, password min length (6), name length (2-50), role (CANDIDATE or RECRUITER)

### 2. AuthController Updates (`backend/src/main/java/com/examportal/controller/AuthController.java`)
- Added `/auth/register` POST endpoint
- Creates new user with UserService
- Automatically logs in user after successful registration
- Returns JWT token and user info (same as login)
- Handles duplicate email errors gracefully

## Frontend Changes

### 1. SignUp Component (`frontend/src/pages/SignUp.tsx`)
- Two-step registration flow:
  - Step 1: Role selection (Candidate or Recruiter)
  - Step 2: Registration form
- Form fields: firstName, lastName, email, password, confirmPassword
- Client-side validation:
  - Password match check
  - Minimum password length (6 characters)
  - Required fields validation
- Automatic login after successful registration
- Navigation back to login page

### 2. App.tsx Updates
- Added SignUp component import
- Added `showSignUp` state to toggle between login and signup
- Handlers for signup success and navigation

### 3. Login.tsx Updates
- Added `onShowSignUp` prop
- Updated "Sign Up" button to navigate to signup page (removed placeholder alert)

### 4. API Service (`frontend/src/services/api.ts`)
- Already had `register` function implemented

## User Flow

1. User clicks "Sign Up" on login page
2. User selects role (Candidate or Recruiter)
3. User fills registration form
4. Backend validates and creates user
5. User is automatically logged in
6. User is redirected to dashboard

## Security Features

- Password hashing (handled by UserService with BCrypt)
- JWT token generation on registration
- Email uniqueness validation
- Role-based access control
- Input validation on both frontend and backend

## Testing

To test the signup functionality:

1. Start the backend: `docker-compose up`
2. Start the frontend: `cd frontend && npm run dev`
3. Navigate to login page
4. Click "Sign Up"
5. Select a role
6. Fill in the registration form
7. Submit and verify automatic login

## API Endpoint

```
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CANDIDATE"
}

Response (201 Created):
{
  "accessToken": "jwt-token...",
  "refreshToken": "refresh-token...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "user": {
    "id": "uuid",
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "CANDIDATE"
  }
}
```
