import React, { createContext, useContext, useState, useCallback } from "react";
import documentService from "../services/documentService";

const DocumentContext = createContext(null);

export function DocumentProvider({ children }) {
  const [documents, setDocuments]   = useState([]);
  const [loading,   setLoading]     = useState(false);
  const [totalPages,setTotalPages]  = useState(0);
  const [currentPage,setCurrentPage]= useState(0);

  const loadDocuments = useCallback(async (page = 0) => {
    setLoading(true);
    try {
      const { data } = await documentService.list(page);
      setDocuments(data.data.content || []);
      setTotalPages(data.data.totalPages || 0);
      setCurrentPage(page);
    } finally {
      setLoading(false);
    }
  }, []);

  const removeDocument = useCallback((id) => {
    setDocuments((prev) => prev.filter((d) => d.documentId !== id));
  }, []);

  return (
    <DocumentContext.Provider value={{
      documents, loading, totalPages, currentPage,
      loadDocuments, removeDocument, setDocuments,
    }}>
      {children}
    </DocumentContext.Provider>
  );
}

export const useDocuments = () => {
  const ctx = useContext(DocumentContext);
  if (!ctx) throw new Error("useDocuments must be used inside DocumentProvider");
  return ctx;
};
