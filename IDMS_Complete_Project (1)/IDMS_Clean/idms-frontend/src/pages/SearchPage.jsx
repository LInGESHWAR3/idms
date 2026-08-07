import React, { useState, useCallback } from "react";
import { searchService } from "../services/searchService";
import { CATEGORY_COLORS, STATUS_STYLES, FILE_ICONS } from "../utils/constants";
import { formatDate, formatBytes, truncate, debounce, getErrorMessage } from "../utils/helpers";
import { Search, X, FileText, Loader2 } from "lucide-react";

function ResultCard({ doc }) {
  const icon = FILE_ICONS[doc.fileType] || "📄";
  const cat  = CATEGORY_COLORS[doc.categoryName] || CATEGORY_COLORS.Other;
  const st   = STATUS_STYLES[doc.status]          || STATUS_STYLES.PENDING;

  // Highlight matched terms in yellow
  const highlight = (text, q) => {
    if (!text || !q) return text;
    const parts = text.split(new RegExp(`(${q.replace(/[.*+?^${}()|[\]\\]/g,"\\$&")})`, "gi"));
    return parts.map((p, i) =>
      p.toLowerCase() === q.toLowerCase()
        ? <mark key={i} className="bg-yellow-200 text-gray-800 rounded px-0.5">{p}</mark>
        : p
    );
  };

  return (
    <div className="card hover:shadow-md transition-all duration-200">
      <div className="flex items-start gap-3">
        <span className="text-2xl flex-shrink-0 mt-0.5">{icon}</span>
        <div className="flex-1 min-w-0">
          <p className="font-semibold text-gray-800 text-sm mb-1">{truncate(doc.fileName, 60)}</p>
          <div className="flex flex-wrap gap-1.5 mb-2">
            {doc.categoryName && (
              <span className={`badge ${cat.bg} ${cat.text}`}>{doc.categoryName}</span>
            )}
            <span className={`badge ${st.bg} ${st.text}`}>{st.label}</span>
          </div>
          {doc.matchSnippet && (
            <p className="text-xs text-gray-500 bg-gray-50 rounded-lg p-2 border border-gray-100 leading-relaxed line-clamp-3">
              {doc.matchSnippet}
            </p>
          )}
          <div className="flex items-center gap-3 mt-2 text-xs text-gray-400">
            <span>{formatDate(doc.uploadedAt)}</span>
            <span>·</span>
            <span>{formatBytes(doc.fileSizeKb)}</span>
            {doc.uploaderName && <><span>·</span><span>{doc.uploaderName}</span></>}
          </div>
        </div>
      </div>
    </div>
  );
}

export default function SearchPage() {
  const [query,   setQuery]   = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);
  const [error,   setError]   = useState("");

  const doSearch = useCallback(async (q) => {
    if (!q.trim()) { setResults([]); setSearched(false); return; }
    setLoading(true);
    setError("");
    setSearched(true);
    try {
      const { data } = await searchService.search(q);
      setResults(data.data || []);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  // Debounced version for auto-search on typing
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const debouncedSearch = useCallback(debounce(doSearch, 400), [doSearch]);

  const handleChange = (e) => {
    const v = e.target.value;
    setQuery(v);
    debouncedSearch(v);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    doSearch(query);
  };

  const clear = () => {
    setQuery("");
    setResults([]);
    setSearched(false);
    setError("");
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-800">Search Documents</h1>
        <p className="text-gray-500 text-sm mt-1">
          Full-text search across filenames, descriptions, and extracted document content.
        </p>
      </div>

      {/* Search bar */}
      <form onSubmit={handleSubmit} className="relative">
        <Search className="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
        <input
          className="input pl-11 pr-24 py-3.5 text-base rounded-2xl shadow-sm"
          type="text"
          placeholder="Search documents, content, categories…"
          value={query}
          onChange={handleChange}
          autoFocus
        />
        {query && (
          <button
            type="button"
            onClick={clear}
            className="absolute right-20 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        )}
        <button
          type="submit"
          className="absolute right-2.5 top-1/2 -translate-y-1/2 btn-primary py-2 px-4 text-sm"
          disabled={loading}
        >
          {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : "Search"}
        </button>
      </form>

      {/* Error */}
      {error && (
        <div className="p-3 bg-red-50 border border-red-200 text-red-700 rounded-xl text-sm">{error}</div>
      )}

      {/* Loading skeleton */}
      {loading && (
        <div className="space-y-3">
          {[1, 2, 3].map((i) => (
            <div key={i} className="card animate-pulse h-28 bg-gray-100" />
          ))}
        </div>
      )}

      {/* Results */}
      {!loading && searched && (
        <>
          <p className="text-sm text-gray-500 font-medium">
            {results.length === 0
              ? `No results found for "${query}"`
              : `${results.length} result${results.length !== 1 ? "s" : ""} found for "${query}"`}
          </p>

          {results.length === 0 ? (
            <div className="card text-center py-16">
              <FileText className="w-12 h-12 text-gray-200 mx-auto mb-4" />
              <h3 className="font-semibold text-gray-500 mb-2">No documents found</h3>
              <p className="text-gray-400 text-sm">
                Try a different search term or check that the document has been OCR-processed.
              </p>
            </div>
          ) : (
            <div className="space-y-3">
              {results.map((doc) => (
                <ResultCard key={doc.documentId} doc={doc} />
              ))}
            </div>
          )}
        </>
      )}

      {/* Empty state */}
      {!loading && !searched && (
        <div className="card text-center py-16">
          <Search className="w-12 h-12 text-gray-200 mx-auto mb-4" />
          <h3 className="font-semibold text-gray-500 mb-2">Start searching</h3>
          <p className="text-gray-400 text-sm">
            Type a keyword above to search across all your documents and their extracted text content.
          </p>
        </div>
      )}
    </div>
  );
}
