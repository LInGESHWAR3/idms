import React, { useEffect, useState, useCallback } from "react";
import documentService from "../services/documentService";
import { CATEGORY_COLORS, STATUS_STYLES, FILE_ICONS } from "../utils/constants";
import { formatBytes, formatDate, truncate, getErrorMessage } from "../utils/helpers";
import { LayoutGrid, List, Trash2, RefreshCw, FileText, ChevronLeft, ChevronRight } from "lucide-react";

function StatusBadge({ status }) {
  const s = STATUS_STYLES[status] || STATUS_STYLES.PENDING;
  return (
    <span className={`badge ${s.bg} ${s.text} ${status === "PROCESSING" ? "animate-pulse-slow" : ""}`}>
      {status === "PROCESSING" && <span className="w-1.5 h-1.5 rounded-full bg-amber-500 mr-1 animate-pulse" />}
      {s.label}
    </span>
  );
}

function CategoryBadge({ name }) {
  const c = CATEGORY_COLORS[name] || CATEGORY_COLORS.Other;
  if (!name) return null;
  return <span className={`badge ${c.bg} ${c.text}`}>{name}</span>;
}

function DocCard({ doc, onDelete }) {
  const icon = FILE_ICONS[doc.fileType] || "📄";
  return (
    <div className="card hover:shadow-md transition-all duration-200 cursor-pointer group">
      <div className="flex items-start justify-between mb-3">
        <span className="text-3xl">{icon}</span>
        <button
          onClick={(e) => { e.stopPropagation(); onDelete(doc.documentId); }}
          className="opacity-0 group-hover:opacity-100 text-gray-300 hover:text-red-500 transition-all"
        >
          <Trash2 className="w-4 h-4" />
        </button>
      </div>
      <p className="font-medium text-gray-800 text-sm mb-2 leading-tight" title={doc.fileName}>
        {truncate(doc.fileName, 35)}
      </p>
      <div className="flex flex-wrap gap-1 mb-3">
        <CategoryBadge name={doc.categoryName} />
        <StatusBadge   status={doc.status} />
      </div>
      <div className="flex items-center justify-between text-xs text-gray-400">
        <span>{formatDate(doc.uploadedAt)}</span>
        <span>{formatBytes(doc.fileSizeKb)}</span>
      </div>
    </div>
  );
}

function DocRow({ doc, onDelete }) {
  const icon = FILE_ICONS[doc.fileType] || "📄";
  return (
    <tr className="border-b border-gray-50 hover:bg-gray-50 group">
      <td className="py-3 px-4">
        <div className="flex items-center gap-3">
          <span>{icon}</span>
          <span className="text-sm font-medium text-gray-800">{truncate(doc.fileName, 45)}</span>
        </div>
      </td>
      <td className="py-3 px-4"><CategoryBadge name={doc.categoryName} /></td>
      <td className="py-3 px-4"><StatusBadge   status={doc.status} /></td>
      <td className="py-3 px-4 text-sm text-gray-500">{formatDate(doc.uploadedAt)}</td>
      <td className="py-3 px-4 text-sm text-gray-400">{formatBytes(doc.fileSizeKb)}</td>
      <td className="py-3 px-4">
        <button onClick={() => onDelete(doc.documentId)}
          className="opacity-0 group-hover:opacity-100 text-gray-300 hover:text-red-500 transition-all">
          <Trash2 className="w-4 h-4" />
        </button>
      </td>
    </tr>
  );
}

export default function RepositoryPage() {
  const [docs, setDocs]       = useState([]);
  const [page, setPage]       = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [view, setView]       = useState("grid"); // "grid" | "list"
  const [error, setError]     = useState("");

  const loadDocs = useCallback(async (p = 0) => {
    setLoading(true);
    setError("");
    try {
      const { data } = await documentService.list(p, 20);
      setDocs(data.data.content || []);
      setTotalPages(data.data.totalPages || 0);
      setPage(p);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadDocs(0); }, [loadDocs]);

  const handleDelete = async (id) => {
    if (!window.confirm("Move this document to trash?")) return;
    try {
      await documentService.delete(id);
      loadDocs(page);
    } catch (err) {
      alert(getErrorMessage(err));
    }
  };

  return (
    <div className="space-y-5">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">Document Repository</h1>
          <p className="text-gray-500 text-sm mt-0.5">{docs.length} document(s) on this page</p>
        </div>
        <div className="flex items-center gap-2">
          <button onClick={() => loadDocs(page)} className="btn-secondary p-2.5">
            <RefreshCw className="w-4 h-4" />
          </button>
          <div className="flex border border-gray-200 rounded-xl overflow-hidden">
            <button onClick={() => setView("grid")}
              className={`p-2.5 transition-colors ${view==="grid" ? "bg-[#1B3A5C] text-white" : "bg-white text-gray-500 hover:bg-gray-50"}`}>
              <LayoutGrid className="w-4 h-4" />
            </button>
            <button onClick={() => setView("list")}
              className={`p-2.5 transition-colors ${view==="list" ? "bg-[#1B3A5C] text-white" : "bg-white text-gray-500 hover:bg-gray-50"}`}>
              <List className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {error && <div className="p-3 bg-red-50 border border-red-200 text-red-700 rounded-xl text-sm">{error}</div>}

      {loading ? (
        <div className={view === "grid"
          ? "grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4"
          : "space-y-2"}>
          {Array.from({length: 8}).map((_, i) => (
            <div key={i} className="card animate-pulse h-36 bg-gray-100" />
          ))}
        </div>
      ) : docs.length === 0 ? (
        <div className="card text-center py-20">
          <FileText className="w-12 h-12 text-gray-200 mx-auto mb-4" />
          <h3 className="font-semibold text-gray-500 mb-2">No documents yet</h3>
          <p className="text-gray-400 text-sm">Upload your first document to get started.</p>
        </div>
      ) : view === "grid" ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          {docs.map(doc => <DocCard key={doc.documentId} doc={doc} onDelete={handleDelete} />)}
        </div>
      ) : (
        <div className="card p-0 overflow-hidden">
          <table className="w-full">
            <thead className="bg-gray-50 border-b border-gray-100">
              <tr>
                {["Name","Category","Status","Date","Size",""].map(h => (
                  <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase tracking-wide py-3 px-4">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {docs.map(doc => <DocRow key={doc.documentId} doc={doc} onDelete={handleDelete} />)}
            </tbody>
          </table>
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-2">
          <button onClick={() => loadDocs(page - 1)} disabled={page === 0} className="btn-secondary p-2 disabled:opacity-40">
            <ChevronLeft className="w-4 h-4" />
          </button>
          <span className="text-sm text-gray-500">Page {page + 1} of {totalPages}</span>
          <button onClick={() => loadDocs(page + 1)} disabled={page >= totalPages - 1} className="btn-secondary p-2 disabled:opacity-40">
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      )}
    </div>
  );
}
