import React, { useEffect, useState } from "react";
import { adminService } from "../services/searchService";
import { formatDateTime, getErrorMessage, truncate } from "../utils/helpers";
import { Shield, Users, ClipboardList, CheckCircle, XCircle, RefreshCw, ChevronLeft, ChevronRight } from "lucide-react";

const ROLE_COLORS = {
  ADMIN:    "bg-red-100 text-red-700",
  MANAGER:  "bg-purple-100 text-purple-700",
  EMPLOYEE: "bg-blue-100 text-blue-700",
};

const ACTION_COLORS = {
  UPLOAD:   "bg-green-100 text-green-700",
  DELETE:   "bg-red-100 text-red-700",
  LOGIN:    "bg-blue-100 text-blue-700",
  SEARCH:   "bg-purple-100 text-purple-700",
  OVERRIDE: "bg-amber-100 text-amber-700",
  REGISTER: "bg-teal-100 text-teal-700",
};

export default function AdminPage() {
  const [tab, setTab]         = useState("users");  // "users" | "audit"
  const [users, setUsers]     = useState([]);
  const [audit, setAudit]     = useState([]);
  const [page, setPage]       = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError]     = useState("");

  const loadUsers = async (p = 0) => {
    setLoading(true); setError("");
    try {
      const { data } = await adminService.getUsers(p);
      setUsers(data.data.content || []);
      setTotalPages(data.data.totalPages || 0);
      setPage(p);
    } catch (e) { setError(getErrorMessage(e)); }
    finally { setLoading(false); }
  };

  const loadAudit = async (p = 0) => {
    setLoading(true); setError("");
    try {
      const { data } = await adminService.getAuditLog(p);
      setAudit(data.data.content || []);
      setTotalPages(data.data.totalPages || 0);
      setPage(p);
    } catch (e) { setError(getErrorMessage(e)); }
    finally { setLoading(false); }
  };

  useEffect(() => {
    if (tab === "users") loadUsers(0);
    else loadAudit(0);
  }, [tab]);  // eslint-disable-line

  const handleRoleChange = async (userId, currentRole) => {
    const roles   = ["EMPLOYEE", "MANAGER", "ADMIN"];
    const next    = roles[(roles.indexOf(currentRole) + 1) % roles.length];
    const confirm = window.confirm(`Change role to ${next}?`);
    if (!confirm) return;
    try {
      await adminService.changeRole(userId, next);
      loadUsers(page);
    } catch (e) { alert(getErrorMessage(e)); }
  };

  const handleToggleStatus = async (userId) => {
    if (!window.confirm("Toggle this user's active status?")) return;
    try {
      await adminService.toggleStatus(userId);
      loadUsers(page);
    } catch (e) { alert(getErrorMessage(e)); }
  };

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-2xl font-bold text-gray-800 flex items-center gap-2">
          <Shield className="w-6 h-6 text-red-500" /> Admin Panel
        </h1>
        <p className="text-gray-500 text-sm mt-1">Manage users, roles, and system activity logs.</p>
      </div>

      {/* Tab switcher */}
      <div className="flex gap-2 border-b border-gray-200">
        {[
          { key: "users", icon: Users,         label: "User Management" },
          { key: "audit", icon: ClipboardList, label: "Audit Log"       },
        ].map(({ key, icon: Icon, label }) => (
          <button
            key={key}
            onClick={() => { setTab(key); setPage(0); }}
            className={`flex items-center gap-2 px-4 py-2.5 text-sm font-medium border-b-2 transition-all -mb-px
              ${tab === key
                ? "border-[#1B3A5C] text-[#1B3A5C]"
                : "border-transparent text-gray-500 hover:text-gray-700"}`}
          >
            <Icon className="w-4 h-4" />
            {label}
          </button>
        ))}
        <div className="flex-1" />
        <button
          onClick={() => tab === "users" ? loadUsers(page) : loadAudit(page)}
          className="btn-secondary mb-1 py-1.5 text-xs"
        >
          <RefreshCw className="w-3.5 h-3.5" /> Refresh
        </button>
      </div>

      {error && (
        <div className="p-3 bg-red-50 border border-red-200 text-red-700 rounded-xl text-sm">{error}</div>
      )}

      {/* ── USER MANAGEMENT TAB ── */}
      {tab === "users" && (
        <div className="card p-0 overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 border-b border-gray-100">
              <tr>
                {["Name","Email","Role","Status","Joined","Actions"].map(h => (
                  <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase tracking-wide py-3 px-4">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {loading ? (
                Array.from({length:5}).map((_,i) => (
                  <tr key={i} className="border-b border-gray-50">
                    {Array.from({length:6}).map((_,j) => (
                      <td key={j} className="py-3 px-4">
                        <div className="h-4 bg-gray-100 animate-pulse rounded w-24" />
                      </td>
                    ))}
                  </tr>
                ))
              ) : users.map(user => (
                <tr key={user.userId} className="border-b border-gray-50 hover:bg-gray-50">
                  <td className="py-3 px-4">
                    <div className="flex items-center gap-2">
                      <div className="w-7 h-7 rounded-full bg-[#1B3A5C] text-white text-xs font-bold flex items-center justify-center flex-shrink-0">
                        {user.fullName?.[0]?.toUpperCase()}
                      </div>
                      <span className="font-medium text-gray-800">{user.fullName}</span>
                    </div>
                  </td>
                  <td className="py-3 px-4 text-gray-500">{truncate(user.email, 30)}</td>
                  <td className="py-3 px-4">
                    <button
                      onClick={() => handleRoleChange(user.userId, user.role)}
                      className={`badge ${ROLE_COLORS[user.role] || "bg-gray-100 text-gray-700"} cursor-pointer hover:opacity-80 transition-opacity`}
                      title="Click to change role"
                    >
                      {user.role}
                    </button>
                  </td>
                  <td className="py-3 px-4">
                    <button
                      onClick={() => handleToggleStatus(user.userId)}
                      className={`flex items-center gap-1 text-xs font-medium transition-opacity hover:opacity-70 ${
                        user.isActive ? "text-green-600" : "text-red-500"
                      }`}
                    >
                      {user.isActive
                        ? <><CheckCircle className="w-3.5 h-3.5" /> Active</>
                        : <><XCircle    className="w-3.5 h-3.5" /> Inactive</>
                      }
                    </button>
                  </td>
                  <td className="py-3 px-4 text-gray-400 text-xs">
                    {user.createdAt ? new Date(user.createdAt).toLocaleDateString("en-IN") : "—"}
                  </td>
                  <td className="py-3 px-4">
                    <span className="text-xs text-gray-400 italic">Click badges to change</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* ── AUDIT LOG TAB ── */}
      {tab === "audit" && (
        <div className="card p-0 overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 border-b border-gray-100">
              <tr>
                {["User","Action","Entity","Description","IP","Timestamp"].map(h => (
                  <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase tracking-wide py-3 px-4">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {loading ? (
                Array.from({length:8}).map((_,i) => (
                  <tr key={i} className="border-b border-gray-50">
                    {Array.from({length:6}).map((_,j) => (
                      <td key={j} className="py-3 px-4">
                        <div className="h-4 bg-gray-100 animate-pulse rounded w-20" />
                      </td>
                    ))}
                  </tr>
                ))
              ) : audit.map(log => (
                <tr key={log.logId} className="border-b border-gray-50 hover:bg-gray-50">
                  <td className="py-2.5 px-4 font-medium text-gray-800">{log.user?.fullName || "—"}</td>
                  <td className="py-2.5 px-4">
                    <span className={`badge ${ACTION_COLORS[log.action] || "bg-gray-100 text-gray-600"}`}>
                      {log.action}
                    </span>
                  </td>
                  <td className="py-2.5 px-4 text-gray-500 text-xs">
                    {log.entityType ? `${log.entityType} #${log.entityId}` : "—"}
                  </td>
                  <td className="py-2.5 px-4 text-gray-400 text-xs max-w-xs">
                    {truncate(log.description || "—", 50)}
                  </td>
                  <td className="py-2.5 px-4 text-gray-400 text-xs font-mono">{log.ipAddress || "—"}</td>
                  <td className="py-2.5 px-4 text-gray-400 text-xs">{formatDateTime(log.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-2">
          <button
            onClick={() => tab === "users" ? loadUsers(page-1) : loadAudit(page-1)}
            disabled={page === 0}
            className="btn-secondary p-2 disabled:opacity-40"
          >
            <ChevronLeft className="w-4 h-4" />
          </button>
          <span className="text-sm text-gray-500">Page {page+1} of {totalPages}</span>
          <button
            onClick={() => tab === "users" ? loadUsers(page+1) : loadAudit(page+1)}
            disabled={page >= totalPages-1}
            className="btn-secondary p-2 disabled:opacity-40"
          >
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      )}
    </div>
  );
}
