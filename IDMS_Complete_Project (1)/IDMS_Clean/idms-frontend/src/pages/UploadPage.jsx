import React, { useState, useCallback } from "react";
import { useDropzone } from "react-dropzone";
import documentService from "../services/documentService";
import { CloudUpload, X, CheckCircle, AlertCircle, Loader2, FileText } from "lucide-react";
import { formatBytes, getErrorMessage } from "../utils/helpers";

const ACCEPTED = {
  "application/pdf": [".pdf"],
  "application/msword": [".doc"],
  "application/vnd.openxmlformats-officedocument.wordprocessingml.document": [".docx"],
  "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": [".xlsx"],
  "image/png":  [".png"],
  "image/jpeg": [".jpg",".jpeg"],
  "image/tiff": [".tiff",".tif"],
};

function QueueItem({ item, onRemove }) {
  const icon = item.status === "done" ? <CheckCircle className="w-5 h-5 text-green-500" />
             : item.status === "error" ? <AlertCircle className="w-5 h-5 text-red-500" />
             : item.status === "uploading" ? <Loader2 className="w-5 h-5 text-blue-500 animate-spin" />
             : <FileText className="w-5 h-5 text-gray-400" />;

  return (
    <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-xl border border-gray-100">
      {icon}
      <div className="flex-1 min-w-0">
        <p className="text-sm font-medium text-gray-800 truncate">{item.file.name}</p>
        <p className="text-xs text-gray-400">{formatBytes(Math.round(item.file.size / 1024))}</p>
        {item.status === "uploading" && (
          <div className="mt-1.5 h-1.5 bg-gray-200 rounded-full overflow-hidden">
            <div className="h-full bg-blue-500 rounded-full transition-all duration-300"
                 style={{ width: `${item.progress}%` }} />
          </div>
        )}
        {item.status === "error" && <p className="text-xs text-red-500 mt-0.5">{item.error}</p>}
        {item.status === "done"  && <p className="text-xs text-green-600 mt-0.5">Uploaded — OCR processing started</p>}
      </div>
      {item.status === "pending" && (
        <button onClick={() => onRemove(item.id)} className="text-gray-400 hover:text-red-500 transition-colors">
          <X className="w-4 h-4" />
        </button>
      )}
    </div>
  );
}

export default function UploadPage() {
  const [queue, setQueue]           = useState([]);
  const [description, setDescription] = useState("");
  const [uploading, setUploading]   = useState(false);

  const onDrop = useCallback((accepted) => {
    const items = accepted.map(file => ({
      id: `${file.name}-${Date.now()}-${Math.random()}`,
      file,
      status: "pending",
      progress: 0,
      error: null,
    }));
    setQueue(prev => [...prev, ...items]);
  }, []);

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: ACCEPTED,
    maxSize: 50 * 1024 * 1024,
    multiple: true,
  });

  const removeItem = (id) => setQueue(prev => prev.filter(i => i.id !== id));

  const updateItem = (id, patch) =>
    setQueue(prev => prev.map(i => i.id === id ? { ...i, ...patch } : i));

  const uploadAll = async () => {
    const pending = queue.filter(i => i.status === "pending");
    if (!pending.length) return;
    setUploading(true);
    for (const item of pending) {
      updateItem(item.id, { status: "uploading", progress: 0 });
      try {
        await documentService.upload(item.file, description, (pct) =>
          updateItem(item.id, { progress: pct })
        );
        updateItem(item.id, { status: "done", progress: 100 });
      } catch (err) {
        updateItem(item.id, { status: "error", error: getErrorMessage(err) });
      }
    }
    setUploading(false);
    setDescription("");
  };

  const pendingCount = queue.filter(i => i.status === "pending").length;

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-800">Upload Documents</h1>
        <p className="text-gray-500 text-sm mt-1">Supported: PDF, DOCX, XLSX, PNG, JPG, TIFF · Max 50 MB per file</p>
      </div>

      {/* Drop zone */}
      <div
        {...getRootProps()}
        className={`border-2 border-dashed rounded-2xl p-12 text-center cursor-pointer transition-all duration-200
          ${isDragActive
            ? "border-blue-500 bg-blue-50 scale-[1.01]"
            : "border-gray-300 hover:border-blue-400 hover:bg-gray-50"}`}
      >
        <input {...getInputProps()} />
        <CloudUpload className={`w-12 h-12 mx-auto mb-4 ${isDragActive ? "text-blue-500" : "text-gray-300"}`} />
        <p className="text-base font-semibold text-gray-700">
          {isDragActive ? "Drop files here…" : "Drag & drop files here"}
        </p>
        <p className="text-sm text-gray-400 mt-1">or click to browse your computer</p>
      </div>

      {/* Description */}
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Description (optional)</label>
        <textarea
          className="input resize-none"
          rows={2}
          placeholder="Add a description for these documents…"
          value={description}
          onChange={e => setDescription(e.target.value)}
        />
      </div>

      {/* Queue */}
      {queue.length > 0 && (
        <div className="space-y-2">
          <p className="text-sm font-medium text-gray-600">{queue.length} file(s) in queue</p>
          {queue.map(item => (
            <QueueItem key={item.id} item={item} onRemove={removeItem} />
          ))}
        </div>
      )}

      {/* Actions */}
      <div className="flex gap-3">
        <button
          className="btn-primary flex-1"
          onClick={uploadAll}
          disabled={uploading || pendingCount === 0}
        >
          {uploading ? <Loader2 className="w-4 h-4 animate-spin" /> : <CloudUpload className="w-4 h-4" />}
          {uploading ? "Uploading…" : `Upload ${pendingCount > 0 ? pendingCount : ""} File${pendingCount !== 1 ? "s" : ""}`}
        </button>
        {queue.length > 0 && !uploading && (
          <button className="btn-secondary" onClick={() => setQueue([])}>Clear All</button>
        )}
      </div>
    </div>
  );
}
