import React from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

export default function ProtectedRoute({ children, requireAdmin = false, requireManager = false }) {
  const { user, isAdmin, isManager } = useAuth();
  if (!user)                         return <Navigate to="/login"  replace />;
  if (requireAdmin   && !isAdmin)    return <Navigate to="/"       replace />;
  if (requireManager && !isManager)  return <Navigate to="/"       replace />;
  return children;
}
