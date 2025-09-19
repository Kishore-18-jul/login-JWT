# 🌐 Web Interface for JWT Authentication System

## 📁 Created Web Pages

Your login system now includes a complete web interface with the following pages:

### **📄 Pages Created:**

1. **`index.html`** - Landing page with navigation
   - Welcome page with links to login/signup
   - Auto-redirects authenticated users to dashboard

2. **`login.html`** - User login page
   - Email and password authentication
   - JWT token handling
   - Error message display
   - Redirect to dashboard on success

3. **`signup.html`** - User registration page
   - Complete registration form (name, email, password, role)
   - Password confirmation validation
   - Account creation with encrypted passwords

4. **`dashboard.html`** - Protected user dashboard
   - User information display
   - JWT token status monitoring
   - Protected data loading functionality
   - Logout capability

### **🎨 Styling & Scripts:**

- **`css/style.css`** - Modern responsive styling
  - Beautiful gradient backgrounds
  - Card-based layouts
  - Mobile-friendly design
  - Smooth animations

- **`js/auth.js`** - JWT authentication utilities
  - Token management (localStorage)
  - API request handling
  - Authentication state checking
  - Auto-logout on token expiry

## 🚀 How to Use Your Web Interface

### **1. Start the Application:**
```bash
mvn spring-boot:run
```

### **2. Access the Web Interface:**
- **Home**: http://localhost:8081/
- **Login**: http://localhost:8081/login.html
- **Signup**: http://localhost:8081/signup.html
- **Dashboard**: http://localhost:8081/dashboard.html (protected)

### **3. Test the Complete Flow:**

1. **Visit Home Page**: Navigate to http://localhost:8081/
2. **Create Account**: Click "Create Account" → Fill registration form
3. **Login**: Use your credentials to sign in
4. **Dashboard**: Automatically redirected to protected dashboard
5. **Test Protected Data**: Click "Load User Data" to test JWT authentication
6. **Logout**: Use logout button to clear session

## 🔐 Security Features

- **JWT Token Storage**: Secure localStorage management
- **Auto-Logout**: Automatic logout on token expiry
- **Protected Routes**: Dashboard requires valid JWT
- **Password Validation**: Client-side and server-side validation
- **Error Handling**: User-friendly error messages

## 🎯 API Integration

The web pages integrate with your existing JWT API endpoints:

- **POST** `/api/auth/signup` - User registration
- **POST** `/api/auth/signin` - User login (returns JWT)
- **GET** `/api/logins` - Protected data (requires JWT)

## 📱 Features

### **Authentication Pages:**
- ✅ Form validation
- ✅ Password confirmation
- ✅ Role selection
- ✅ Error/success messages
- ✅ Auto-redirect on success

### **Dashboard:**
- ✅ User profile display
- ✅ JWT token information
- ✅ Protected data loading
- ✅ Token expiry monitoring
- ✅ Secure logout

### **Design:**
- ✅ Responsive design (mobile-friendly)
- ✅ Modern UI with gradients
- ✅ Smooth animations
- ✅ Professional styling

## 🔧 Technical Implementation

- **Frontend**: Vanilla HTML/CSS/JavaScript
- **Authentication**: JWT Bearer tokens
- **Storage**: Browser localStorage
- **API**: RESTful endpoints with Spring Boot
- **Security**: Spring Security with JWT filters

## 🛠️ Customization

You can easily customize:
- **Colors**: Edit the CSS gradient values
- **Layout**: Modify HTML structure
- **Validation**: Update JavaScript validation rules
- **API URLs**: Change base URL in `auth.js`

Your login system now has a complete, professional web interface! 🎉