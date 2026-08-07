import React, { useState, useEffect } from "react";
import Modal from "../Common/Modal";
import documentService from "../../services/documentService";
import { FILE_ICONS, STATUS_STYLES, CATEGORY_COLORS } from "../../utils/constants";
import { formatBytes, formatDateTime } from "../../utils/helpers";
import { FileText, Eye } from "lucide-react";

export default function DocumentPreview({ doc, isOpen, onClose }) {
  const [ocrText, setOcrText] = useState("");
  const [loadingOcr, setLoadingOcr] = useState(false);
  const [activeTab, setActiveTab] = useState("info");

  useEffect(() => {
    if (isOpen && doc && activeTab === "ocr") {
      setLoadingOcr(true);
      documentService.getOcr(doc.documentId)
        .then(r => setOcrText(r.data.data?.extractedText || "No text extracted yet."))
        .catch(() => setOcrText("Failed to load OCR text."))
        .finally(() => setLoadingOcr(false));
    }
  }, [isOpen, doc, activeTab]);

  if (!doc) return null;

  const icon = FILE_ICONS[doc.fileType] || "📄";
  const cat  = CATEGORY_COLORS[doc.categoryName] || CATEGORY_COLORS.Other;
  const st   = STATUS_STYLES[doc.status]          || STATUS_STYLES.PENDING;

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Document Details" size="lg">
      <div className="space-y-5">
        {/* Header */}
        <div className="flex items-center gap-4 p-4 bg-gray-50 rounded-xl">
          <span className="text-4xl">{icon}</span>
          <div>
            <h3 className="font-semibold text-gray-800">{doc.fileName}</h3>
            <p className="text-sm text-gray-400 mt-0.5">
              {formatBytes(doc.fileSizeKb)} · Uploaded by {doc.uploaderName}
            </p>
            <div className="flex gap-1.5 mt-2">
              {doc.categoryName && (
                <span className={`badge ${cat.bg} ${cat.text}`}>{doc.categoryName}</span>
              )}
              <span className={`badge ${st.bg} ${st.text}`}>{st.label}</span>
            </div>
          </div>
        </div>

        {/* Tabs */}
        <div className="flex gap-1 border-b border-gray-100">
          {["info", "ocr"].map(tab => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-4 py-2 text-sm font-medium border-b-2 -mb-px transition-all capitalize ${
                activeTab === tab
                  ? "border-blue-500 text-blue-600"
                  : "border-transparent text-gray-500 hover:text-gray-700"
              }`}
            >
              {tab === "info" ? "File Info" : "OCR Content"}
            </button>
          ))}
        </div>

        {/* Tab content */}
        {activeTab === "info" && (
          <div className="grid grid-cols-2 gap-3">
            {[
              ["Document ID",  `#${doc.documentId}`],
              ["File Type",    doc.fileType],
              ["File Size",    formatBytes(doc.fileSizeKb)],
              ["Version",      `v${doc.version}`],
              ["Status",       st.label],
              ["Category",     doc.categoryName || "Uncategorized"],
              ["Uploaded At",  formatDateTime(doc.uploadedAt)],
              ["Uploaded By",  doc.uploaderName],
              ["Description",  doc.description || "—"],
            ].map(([label, value]) => (
              <div key={label} className="bg-gray-50 rounded-xl p-3">
                <p className="text-xs text-gray-400 mb-0.5">{label}</p>
                <p className="text-sm font-medium text-gray-700 break-all">{value}</p>
              </div>
            ))}
          </div>
        )}

        {activeTab === "ocr" && (
          <div>
            {loadingOcr ? (
              <div className="flex items-center justify-center h-40">
                <div className="w-6 h-6 border-2 border-blue-200 border-t-blue-600 rounded-full animate-spin" />
              </div>
            ) : (
              <div className="bg-gray-50 rounded-xl p-4 max-h-80 overflow-y-auto">
                <pre className="text-xs text-gray-600 whitespace-pre-wrap font-mono leading-relaxed">
                  {ocrText || "No OCR text available."}
                </pre>
              </div>
            )}
          </div>
        )}
      </div>
    </Modal>
  );
}
