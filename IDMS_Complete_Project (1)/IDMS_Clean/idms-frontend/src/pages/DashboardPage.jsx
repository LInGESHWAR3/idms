import React, { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import { analyticsService } from "../services/searchService";
import { formatBytes } from "../utils/helpers";
import { FileText, Users, HardDrive, CheckCircle, TrendingUp } from "lucide-react";
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from "recharts";

function StatCard({ icon: Icon, label, value, color }) {
  return (
    <div className="card flex items-center gap-4">
      <div className={`w-12 h-12 rounded-xl flex items-center justify-center ${color}`}>
        <Icon className="w-6 h-6 text-white" />
      </div>
      <div>
        <p className="text-2xl font-bold text-gray-800">{value}</p>
        <p className="text-sm text-gray-500">{label}</p>
      </div>
    </div>
  );
}

const PIE_COLORS = ["#2563EB","#7C3AED","#059669","#D97706","#6B7280"];

export default function DashboardPage() {
  const { user, isManager } = useAuth();
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (isManager) {
      analyticsService.getSummary()
        .then(r => setStats(r.data.data))
        .catch(console.error)
        .finally(() => setLoading(false));
    } else {
      setLoading(false);
    }
  }, [isManager]);

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-800">Welcome, {user?.fullName?.split(" ")[0]} 👋</h1>
        <p className="text-gray-500 text-sm mt-1">Here's what's happening in your document workspace.</p>
      </div>

      {isManager && !loading && stats && (
        <>
          {/* Stat cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
            <StatCard icon={FileText}    label="Total Documents"   value={stats.totalDocuments?.toLocaleString()} color="bg-blue-600" />
            <StatCard icon={Users}       label="Total Users"       value={stats.totalUsers?.toLocaleString()}     color="bg-purple-600" />
            <StatCard icon={HardDrive}   label="Storage Used"      value={formatBytes(stats.storageUsedKb)}       color="bg-teal-600" />
            <StatCard icon={CheckCircle} label="OCR Processed"     value={stats.ocrProcessedCount?.toLocaleString()} color="bg-green-600" />
          </div>

          {/* Charts */}
          <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
            {/* Upload trend */}
            <div className="card xl:col-span-2">
              <h3 className="font-semibold text-gray-700 mb-4 flex items-center gap-2">
                <TrendingUp className="w-4 h-4 text-blue-600" /> Upload Trend (Last 30 Days)
              </h3>
              <ResponsiveContainer width="100%" height={220}>
                <LineChart data={stats.uploadTrend || []}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                  <XAxis dataKey="date" tick={{ fontSize: 11 }} tickFormatter={d => d?.slice(5)} />
                  <YAxis tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Line type="monotone" dataKey="count" stroke="#2563EB" strokeWidth={2} dot={false} name="Uploads" />
                </LineChart>
              </ResponsiveContainer>
            </div>

            {/* Category pie */}
            <div className="card">
              <h3 className="font-semibold text-gray-700 mb-4">Category Distribution</h3>
              <ResponsiveContainer width="100%" height={220}>
                <PieChart>
                  <Pie data={stats.categoryDistribution || []} dataKey="count" nameKey="name"
                       cx="50%" cy="50%" outerRadius={75} paddingAngle={3}>
                    {(stats.categoryDistribution || []).map((_, i) => (
                      <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                    ))}
                  </Pie>
                  <Legend iconType="circle" iconSize={10} />
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Top uploaders */}
          <div className="card">
            <h3 className="font-semibold text-gray-700 mb-4">Top Uploaders</h3>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-gray-500 border-b border-gray-100">
                    <th className="pb-2 font-medium">Rank</th>
                    <th className="pb-2 font-medium">Name</th>
                    <th className="pb-2 font-medium text-right">Documents</th>
                  </tr>
                </thead>
                <tbody>
                  {(stats.topUploaders || []).map((u, i) => (
                    <tr key={i} className="border-b border-gray-50 hover:bg-gray-50">
                      <td className="py-2.5 text-gray-400 font-mono">#{i + 1}</td>
                      <td className="py-2.5 font-medium text-gray-800">{u.name}</td>
                      <td className="py-2.5 text-right text-blue-600 font-semibold">{u.count}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}

      {!isManager && (
        <div className="card text-center py-16">
          <FileText className="w-12 h-12 text-gray-300 mx-auto mb-4" />
          <h3 className="font-semibold text-gray-600 mb-2">Your Workspace</h3>
          <p className="text-gray-400 text-sm">Use the sidebar to upload, browse, and search your documents.</p>
        </div>
      )}
    </div>
  );
}
