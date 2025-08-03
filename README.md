# Authentication Microservice API Documentation

## Overview

This is a complete authentication microservice built with Spring Boot that provides user registration, email verification, login, password reset, and user profile management functionality using JWT tokens.

## Base URL
```
http://localhost:8080
```

## Authentication

This API uses JWT (JSON Web Token) for authentication. After successful login, include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## API Endpoints

### 1. Health Check

Check if the service is running.

**GET** `/api/health`

**Response:**
```json
{
  "status": "UP",
  "service": "Authentication Microservice",
  "timestamp": "2024-01-15T10:30:00",
  "version": "1.0.0"
}
```

---

### 2. User Registration

Register a new user account.

**POST** `/api/auth/register`

**Request Body:**
```json
{
  "username": "johndoe",
  "email": "john.doe@example.com",
  "password": "securePassword123"
}
```

**Validation Rules:**
- `username`: 3-50 characters, required
- `email`: Valid email format, required
- `password`: Minimum 6 characters, required

**Success Response (200 OK):**
```json
{
  "message": "Registration successful! Please check your email to verify your account."
}
```

**Error Responses:**

**409 Conflict** - User already exists:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 409,
  "error": "User Already Exists",
  "message": "Username already exists",
  "path": "/api/auth/register"
}
```

**400 Bad Request** - Validation failed:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed",
  "path": "/api/auth/register",
  "details": [
    "username: Username is required",
    "email: Please provide a valid email"
  ]
}
```

---

### 3. Email Verification

Verify user email address using token sent via email.

**GET** `/api/auth/verify?token={verification-token}`

**Parameters:**
- `token` (query parameter): Email verification token

**Success Response (200 OK):**
```json
{
  "message": "Email verified successfully! You can now log in."
}
```

**Error Response (400 Bad Request):**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Invalid Token",
  "message": "Invalid or expired verification token",
  "path": "/api/auth/verify"
}
```

---

### 4. User Login

Authenticate user and receive JWT token.

**POST** `/api/auth/login`

**Request Body:**
```json
{
  "username": "johndoe",
  "password": "securePassword123"
}
```

**Success Response (200 OK):**
```json
{
  "message": "Login successful",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "username": "johndoe",
    "email": "john.doe@example.com"
  }
}
```

**Error Responses:**

**401 Unauthorized** - Invalid credentials:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 401,
  "error": "Authentication Failed",
  "message": "Invalid username or password",
  "path": "/api/auth/login"
}
```

**403 Forbidden** - Email not verified:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 403,
  "error": "Account Disabled",
  "message": "Please verify your email before logging in",
  "path": "/api/auth/login"
}
```

---

### 5. Forgot Password

Request password reset email.

**POST** `/api/auth/forgot-password`

**Request Body:**
```json
{
  "email": "john.doe@example.com"
}
```

**Success Response (200 OK):**
```json
{
  "message": "If the email exists, a password reset link has been sent."
}
```

**Note:** For security reasons, the same response is returned whether the email exists or not.

---

### 6. Reset Password

Reset password using token received via email.

**POST** `/api/auth/reset-password?token={reset-token}`

**Parameters:**
- `token` (query parameter): Password reset token

**Request Body:**
```json
{
  "password": "newSecurePassword123"
}
```

**Success Response (200 OK):**
```json
{
  "message": "Password reset successfully!"
}
```

**Error Response (400 Bad Request):**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Invalid Token",
  "message": "Invalid or expired reset token",
  "path": "/api/auth/reset-password"
}
```

---

### 7. Logout

Logout user (client-side token removal).

**POST** `/api/auth/logout`

**Headers:**
```
Authorization: Bearer <jwt-token>
```

**Success Response (200 OK):**
```json
{
  "message": "Logout successful"
}
```

**Note:** In JWT stateless authentication, logout is handled client-side by discarding the token.

---

### 8. Get User Profile

Get current user's profile information.

**GET** `/api/user/profile`

**Headers:**
```
Authorization: Bearer <jwt-token>
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "username": "johndoe",
  "email": "john.doe@example.com",
  "verified": true,
  "createdAt": "2024-01-15T10:30:00"
}
```

**Error Response (401 Unauthorized):**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication required to access this resource",
  "path": "/api/user/profile"
}
```

---

### 9. Update User Profile

Update current user's profile information.

**PUT** `/api/user/profile`

**Headers:**
```
Authorization: Bearer <jwt-token>
```

**Request Body:**
```json
{
  "username": "newusername",
  "email": "newemail@example.com"
}
```

**Success Response (200 OK):**
```json
{
  "message": "Profile updated successfully"
}
```

**Note:** If email is changed, the user will need to verify the new email address.

---

### 10. Delete User Account

Delete current user's account permanently.

**DELETE** `/api/user/account`

**Headers:**
```
Authorization: Bearer <jwt-token>
```

**Success Response (200 OK):**
```json
{
  "message": "Account deleted successfully"
}
```

---

## Error Handling

All API endpoints return consistent error responses with the following structure:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Error Type",
  "message": "Detailed error message",
  "path": "/api/endpoint",
  "details": ["Additional error details if applicable"]
}
```

### Common HTTP Status Codes

- **200 OK**: Request successful
- **400 Bad Request**: Invalid request data or validation failed
- **401 Unauthorized**: Authentication required or invalid token
- **403 Forbidden**: Access denied (e.g., unverified email)
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource already exists
- **500 Internal Server Error**: Unexpected server error

---

## Authentication Flow

### 1. Registration Flow
```
POST /api/auth/register
↓
Email verification sent
↓
GET /api/auth/verify?token=xxx
↓
Account activated
```

### 2. Login Flow
```
POST /api/auth/login
↓
Receive JWT token
↓
Use token in Authorization header
↓
Access protected endpoints
```

### 3. Password Reset Flow
```
POST /api/auth/forgot-password
↓
Reset email sent
↓
POST /api/auth/reset-password?token=xxx
↓
Password updated
```

---

## JWT Token Information

- **Algorithm**: HS256
- **Default Expiration**: 24 hours (86400000 ms)
- **Header Format**: `Authorization: Bearer <token>`
- **Token Structure**: `header.payload.signature`

### Example JWT Payload:
```json
{
  "sub": "johndoe",
  "iat": 1705312200,
  "exp": 1705398600
}
```

---

## Request/Response Examples

### Complete Registration Example

**1. Register User**
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "alice",
  "email": "alice@example.com",
  "password": "securePass123"
}
```

**2. Verify Email** (click link from email or call endpoint)
```http
GET /api/auth/verify?token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**3. Login**
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "alice",
  "password": "securePass123"
}
```

**4. Access Protected Endpoint**
```http
GET /api/user/profile
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Configuration

### Required Environment Variables (Optional)

```bash
JWT_SECRET=your-secret-key-at-least-32-characters-long
JWT_EXPIRATION=86400000
BASE_URL=http://localhost:8080
DATABASE_URL=jdbc:postgresql://localhost:5432/auth_db
DATABASE_USERNAME=auth_user
DATABASE_PASSWORD=auth_password
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
```

### Default Configuration

If environment variables are not set, the following defaults are used:
- JWT Secret: `myVeryLongJwtSecretKeyThatIsAtLeast32CharactersLongForSecurity`
- JWT Expiration: 24 hours
- Base URL: `http://localhost:8080`
- Database: H2 in-memory database

---

## Rate Limiting

Currently, there are no rate limits implemented. For production use, consider implementing:
- Login attempt limits (e.g., 5 attempts per 15 minutes)
- Registration limits per IP
- Password reset request limits

---

## Security Considerations

1. **HTTPS**: Always use HTTPS in production
2. **JWT Secret**: Use a strong, randomly generated secret key
3. **Token Expiration**: Consider shorter expiration times for sensitive applications
4. **Password Policy**: Implement stronger password requirements
5. **Email Verification**: Enforce email verification before allowing login
6. **Rate Limiting**: Implement rate limiting for authentication endpoints

---

## Testing with Postman

### 1. Import Collection
Create a Postman collection with the following requests:

### 2. Environment Variables
Set up environment variables in Postman:
- `baseUrl`: `http://localhost:8080`
- `authToken`: `{{loginResponse.token}}` (auto-populated from login)

### 3. Test Sequence
1. Health Check
2. Register User
3. Verify Email (manual step)
4. Login User
5. Get Profile (requires auth token)
6. Update Profile (requires auth token)

---

## Troubleshooting

### Common Issues

**Issue**: "Invalid or expired token"
**Solution**: Check if JWT token is properly formatted and not expired

**Issue**: "Please verify your email before logging in"
**Solution**: Complete email verification process first

**Issue**: "Username already exists"
**Solution**: Use a different username or login with existing account

**Issue**: "The specified key byte array is X bits which is not secure enough"
**Solution**: Ensure JWT secret is at least 32 characters long

---

## Version History

- **v1.0.0**: Initial release with basic authentication features
  - User registration and login
  - Email verification
  - Password reset
  - JWT authentication
  - User profile management

---

## Support

For issues and questions:
- Check application logs for detailed error messages
- Verify JWT token format and expiration
- Ensure email configuration is correct
- Validate request body format and required fields

---

## License

This API documentation is for the Authentication Microservice project.
