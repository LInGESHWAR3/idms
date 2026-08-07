import React from "react";
import { Trash2, Eye, Download } from "lucide-react";
import { CATEGORY_COLORS, STATUS_STYLES, FILE_ICONS } from "../../utils/constants";
import { formatBytes, formatDate, truncate } from "../../utils/helpers";

export default function DocumentCard({ doc, onDelete, onPreview }) {
  const icon = FILE_ICONS[doc.fileType] || "📄";
  const cat  = CATEGORY_COLORS[doc.categoryName] || CATEGORY_COLORS.Other;
  const st   = STATUS_STYLES[doc.status]          || STATUS_STYLES.PENDING;

  return (
    <div className="card hover:shadow-md transition-all duration-200 group cursor-pointer"
         onClick={() => onPreview && onPreview(doc)}>
      <div className="flex items-start justify-between mb-3">
        <span className="text-3xl">{icon}</span>
        <div className="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
          <button
            onClick={(e) => { e.stopPropagation(); onPreview && onPreview(doc); }}
            className="p-1.5 rounded-lg text-gray-400 hover:text-blue-500 hover:bg-blue-50 transition-all"
            title="Preview"
          >
            <Eye className="w-4 h-4" />
          </button>
          <button
            onClick={(e) => { e.stopPropagation(); onDelete && onDelete(doc.documentId); }}
            className="p-1.5 rounded-lg text-gray-400 hover:text-red-500 hover:bg-red-50 transition-all"
            title="Delete"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </div>

      <p className="font-medium text-gray-800 text-sm mb-2 leading-tight" title={doc.fileName}>
        {truncate(doc.fileName, 35)}
      </p>

      <div className="flex flex-wrap gap-1 mb-3">
        {doc.categoryName && (
          <span className={`badge ${cat.bg} ${cat.text}`}>{doc.categoryName}</span>
        )}
        <span className={`badge ${st.bg} ${st.text} ${doc.status === "PROCESSING" ? "animate-pulse-slow" : ""}`}>
          {doc.status === "PROCESSING" && (
            <span className="w-1.5 h-1.5 rounded-full bg-amber-500 mr-1 inline-block animate-pulse" />
          )}
          {st.label}
        </span>
      </div>

      {doc.aiConfidence && (
        <div className="mb-2">
          <div className="flex justify-between text-xs text-gray-400 mb-0.5">
            <span>AI Confidence</span>
            <span>{Math.round(doc.aiConfidence)}%</span>
          </div>
          <div className="h-1 bg-gray-100 rounded-full overflow-hidden">
            <div
              className="h-full bg-blue-500 rounded-full"
              style={{ width: `${doc.aiConfidence}%` }}
            />
          </div>
        </div>
      )}

      <div className="flex items-center justify-between text-xs text-gray-400 mt-auto pt-2 border-t border-gray-50">
        <span>{formatDate(doc.uploadedAt)}</span>
        <span>{formatBytes(doc.fileSizeKb)}</span>
      </div>
    </div>
  );
}
