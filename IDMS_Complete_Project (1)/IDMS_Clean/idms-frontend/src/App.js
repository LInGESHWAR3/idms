import React from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { useAuth } from "./context/AuthContext";

import LoginPage       from "./pages/LoginPage";
import RegisterPage    from "./pages/RegisterPage";
import DashboardPage   from "./pages/DashboardPage";
import RepositoryPage  from "./pages/RepositoryPage";
import UploadPage      from "./pages/UploadPage";
import SearchPage      from "./pages/SearchPage";
import AnalyticsPage   from "./pages/AnalyticsPage";
import AdminPage       from "./pages/AdminPage";
import NotFoundPage    from "./pages/NotFoundPage";
import Layout          from "./components/Dashboard/Layout";

function PrivateRoute({ children, requireAdmin = false }) {
  const { user, isAdmin } = useAuth();
  if (!user)          return <Navigate to="/login" replace />;
  if (requireAdmin && !isAdmin) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login"    element={<LoginPage    />} />
        <Route path="/register" element={<RegisterPage />} />

        <Route path="/" element={<PrivateRoute><Layout /></PrivateRoute>}>
          <Route index            element={<DashboardPage  />} />
          <Route path="repository" element={<RepositoryPage />} />
          <Route path="upload"    element={<UploadPage     />} />
          <Route path="search"    element={<SearchPage     />} />
          <Route path="analytics" element={<PrivateRoute><AnalyticsPage /></PrivateRoute>} />
          <Route path="admin"     element={<PrivateRoute requireAdmin><AdminPage /></PrivateRoute>} />
        </Route>

        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </BrowserRouter>
  );
}
