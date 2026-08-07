USE idms_db;

-- FULLTEXT indexes for intelligent search
ALTER TABLE documents ADD FULLTEXT INDEX ft_documents_search (file_name, description);
ALTER TABLE ocr_data  ADD FULLTEXT INDEX ft_ocr_search (extracted_text);
