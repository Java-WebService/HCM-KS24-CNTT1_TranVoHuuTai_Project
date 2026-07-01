import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';

// Public Pages
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import ForgotPassword from './pages/ForgotPassword';
import JobDetails from './pages/JobDetails';

// Auth Pages
import ChangePassword from './pages/ChangePassword';

// Role Pages
import AdminDashboard from './pages/admin/Dashboard';
import EmployerDashboard from './pages/employer/Dashboard';
import CreateJob from './pages/employer/CreateJob';
import CandidateApplications from './pages/candidate/Applications';

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/" element={<Layout />}>
            {/* Public Routes */}
            <Route index element={<Home />} />
            <Route path="login" element={<Login />} />
            <Route path="register" element={<Register />} />
            <Route path="forgot-password" element={<ForgotPassword />} />
            <Route path="jobs/:id" element={<JobDetails />} />

            {/* Authenticated Routes */}
            <Route path="change-password" element={
              <ProtectedRoute>
                <ChangePassword />
              </ProtectedRoute>
            } />

            {/* Admin Routes */}
            <Route path="admin" element={
              <ProtectedRoute roles={['ROLE_ADMIN']}>
                <AdminDashboard />
              </ProtectedRoute>
            } />

            {/* Employer Routes */}
            <Route path="employer" element={
              <ProtectedRoute roles={['ROLE_EMPLOYER']}>
                <EmployerDashboard />
              </ProtectedRoute>
            } />
            <Route path="employer/jobs/create" element={
              <ProtectedRoute roles={['ROLE_EMPLOYER']}>
                <CreateJob />
              </ProtectedRoute>
            } />
            <Route path="employer/jobs/:id/edit" element={
              <ProtectedRoute roles={['ROLE_EMPLOYER']}>
                <CreateJob />
              </ProtectedRoute>
            } />

            {/* Candidate Routes */}
            <Route path="candidate/applications" element={
              <ProtectedRoute roles={['ROLE_CANDIDATE']}>
                <CandidateApplications />
              </ProtectedRoute>
            } />
          </Route>
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
