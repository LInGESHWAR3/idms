import React, { useEffect, useState } from "react";
import { analyticsService } from "../services/searchService";
import { formatBytes, getErrorMessage } from "../utils/helpers";
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, BarChart, Bar, Legend
} from "recharts";
import { FileText, Users, HardDrive, CheckCircle, XCircle, TrendingUp, PieChart as PieIcon, BarChart2 } from "lucide-react";

const PIE_COLORS = ["#2563EB", "#7C3AED", "#059669", "#D97706", "#6B7280"];

function StatCard({ icon: Icon, label, value, sub, color }) {
  return (
    <div className="card flex items-center gap-4">
      <div className={`w-12 h-12 rounded-xl flex items-center justify-center flex-shrink-0 ${color}`}>
        <Icon className="w-6 h-6 text-white" />
      </div>
      <div>
        <p className="text-2xl font-bold text-gray-800">{value ?? "—"}</p>
        <p className="text-sm text-gray-500">{label}</p>
        {sub && <p className="text-xs text-gray-400 mt-0.5">{sub}</p>}
      </div>
    </div>
  );
}

export default function AnalyticsPage() {
  const [stats,   setStats]   = useState(null);
  const [loading, setLoading] = useState(true);
  const [error,   setError]   = useState("");

  useEffect(() => {
    analyticsService.getSummary()
      .then((r) => setStats(r.data.data))
      .catch((e) => setError(getErrorMessage(e)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="space-y-4">
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
          {[1,2,3,4].map(i => <div key={i} className="card animate-pulse h-24 bg-gray-100" />)}
        </div>
        <div className="grid grid-cols-1 xl:grid-cols-2 gap-4">
          <div className="card animate-pulse h-64 bg-gray-100" />
          <div className="card animate-pulse h-64 bg-gray-100" />
        </div>
      </div>
    );
  }

  if (error) {
    return <div className="p-4 bg-red-50 border border-red-200 text-red-700 rounded-xl">{error}</div>;
  }

  const ocrTotal  = (stats?.ocrProcessedCount || 0) + (stats?.ocrFailedCount || 0);
  const ocrPct    = ocrTotal > 0 ? Math.round((stats.ocrProcessedCount / ocrTotal) * 100) : 0;
  const ocrChartData = [
    { name: "Processed", value: stats?.ocrProcessedCount || 0 },
    { name: "Failed",    value: stats?.ocrFailedCount    || 0 },
  ];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-800">Analytics Dashboard</h1>
        <p className="text-gray-500 text-sm mt-1">System-wide document statistics and trends.</p>
      </div>

      {/* Stat cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <StatCard icon={FileText}    color="bg-blue-600"   label="Total Documents" value={stats?.totalDocuments?.toLocaleString()} />
        <StatCard icon={Users}       color="bg-purple-600" label="Total Users"     value={stats?.totalUsers?.toLocaleString()} />
        <StatCard icon={HardDrive}   color="bg-teal-600"   label="Storage Used"    value={formatBytes(stats?.storageUsedKb)} />
        <StatCard icon={CheckCircle} color="bg-green-600"  label="OCR Success Rate" value={`${ocrPct}%`} sub={`${stats?.ocrProcessedCount} processed`} />
      </div>

      {/* Upload trend + Category pie */}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
        <div className="card xl:col-span-2">
          <h3 className="font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <TrendingUp className="w-4 h-4 text-blue-600" /> Upload Trend (Last 30 Days)
          </h3>
          {stats?.uploadTrend?.length > 0 ? (
            <ResponsiveContainer width="100%" height={240}>
              <LineChart data={stats.uploadTrend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                <XAxis dataKey="date" tick={{ fontSize: 11 }} tickFormatter={(d) => d?.slice(5)} />
                <YAxis tick={{ fontSize: 11 }} allowDecimals={false} />
                <Tooltip />
                <Line type="monotone" dataKey="count" stroke="#2563EB" strokeWidth={2.5} dot={false} name="Uploads" />
              </LineChart>
            </ResponsiveContainer>
          ) : (
            <div className="h-60 flex items-center justify-center text-gray-400 text-sm">No upload data for the last 30 days</div>
          )}
        </div>

        <div className="card">
          <h3 className="font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <PieIcon className="w-4 h-4 text-purple-600" /> Category Distribution
          </h3>
          {stats?.categoryDistribution?.length > 0 ? (
            <ResponsiveContainer width="100%" height={240}>
              <PieChart>
                <Pie data={stats.categoryDistribution} dataKey="count" nameKey="name"
                     cx="50%" cy="50%" outerRadius={80} paddingAngle={3}>
                  {stats.categoryDistribution.map((_, i) => (
                    <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                  ))}
                </Pie>
                <Legend iconType="circle" iconSize={9} />
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <div className="h-60 flex items-center justify-center text-gray-400 text-sm">No category data available</div>
          )}
        </div>
      </div>

      {/* OCR stats + Top uploaders */}
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-4">
        <div className="card">
          <h3 className="font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <BarChart2 className="w-4 h-4 text-teal-600" /> OCR Processing Results
          </h3>
          <ResponsiveContainer width="100%" height={200}>
            <BarChart data={ocrChartData} barCategoryGap="40%">
              <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
              <XAxis dataKey="name" tick={{ fontSize: 12 }} />
              <YAxis tick={{ fontSize: 11 }} allowDecimals={false} />
              <Tooltip />
              <Bar dataKey="value" name="Documents" radius={[6, 6, 0, 0]}>
                {ocrChartData.map((entry, i) => (
                  <Cell key={i} fill={i === 0 ? "#059669" : "#EF4444"} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h3 className="font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <Users className="w-4 h-4 text-purple-600" /> Top Uploaders
          </h3>
          {stats?.topUploaders?.length > 0 ? (
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-gray-400 border-b border-gray-100 text-xs uppercase tracking-wide">
                  <th className="pb-2 font-medium">#</th>
                  <th className="pb-2 font-medium">Name</th>
                  <th className="pb-2 font-medium text-right">Documents</th>
                </tr>
              </thead>
              <tbody>
                {stats.topUploaders.map((u, i) => (
                  <tr key={i} className="border-b border-gray-50 hover:bg-gray-50">
                    <td className="py-2.5 text-gray-400 font-mono text-xs">#{i + 1}</td>
                    <td className="py-2.5 font-medium text-gray-800">{u.name}</td>
                    <td className="py-2.5 text-right">
                      <span className="bg-blue-100 text-blue-700 font-semibold px-2.5 py-0.5 rounded-full text-xs">
                        {u.count}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <div className="h-40 flex items-center justify-center text-gray-400 text-sm">No uploader data available</div>
          )}
        </div>
      </div>
    </div>
  );
}
