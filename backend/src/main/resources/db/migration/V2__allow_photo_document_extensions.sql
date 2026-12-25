ALTER TABLE documents DROP CONSTRAINT chk_documents_file_extension;

ALTER TABLE documents
    ADD CONSTRAINT chk_documents_file_extension
        CHECK (file_extension IN ('pdf', 'xls', 'xlsx', 'jpg', 'jpeg', 'png'));
