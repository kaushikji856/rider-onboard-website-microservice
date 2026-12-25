package com.riderrecruitment.infrastructure.file;

import com.riderrecruitment.application.document.DocumentContentValidator;
import com.riderrecruitment.application.document.ValidatedDocument;
import com.riderrecruitment.application.exception.DocumentTooLargeException;
import com.riderrecruitment.application.exception.UnsupportedDocumentException;
import com.riderrecruitment.infrastructure.storage.DocumentProperties;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@Component
public class SignatureDocumentContentValidator implements DocumentContentValidator {

    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of("pdf", "xls", "xlsx");
    private static final Set<String> PHOTO_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private static final Set<String> DOCUMENT_MIME_TYPES = Set.of(
            "application/pdf",
            "application/vnd.ms-excel",
            "application/excel",
            "application/x-excel",
            "application/x-msexcel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );
    private static final Set<String> PHOTO_MIME_TYPES = Set.of("image/jpeg", "image/jpg", "image/png", "image/x-png");
    private static final byte[] PDF_SIGNATURE = {'%', 'P', 'D', 'F', '-'};
    private static final byte[] OLE_SIGNATURE = {
            (byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1
    };
    private static final byte[] ZIP_SIGNATURE = {0x50, 0x4B, 0x03, 0x04};
    private static final byte[] JPEG_SIGNATURE = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_SIGNATURE = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    private final DocumentProperties documentProperties;

    public SignatureDocumentContentValidator(DocumentProperties documentProperties) {
        this.documentProperties = documentProperties;
        ZipSecureFile.setMinInflateRatio(0.01d);
        ZipSecureFile.setMaxEntrySize(documentProperties.getMaxFileSizeBytes() * 4);
    }

    @Override
    public ValidatedDocument validate(MultipartFile file, String fieldName) {
        if (file == null || file.isEmpty()) {
            throw new UnsupportedDocumentException(fieldName, label(fieldName) + " is required.");
        }

        long maxSize = documentProperties.getMaxFileSizeBytes();
        if (file.getSize() > maxSize) {
            throw new DocumentTooLargeException(fieldName, label(fieldName) + " must be 5MB or smaller.");
        }

        String originalFilename = sanitiseFilename(file.getOriginalFilename());
        String extension = extensionOf(originalFilename);
        boolean photoUpload = isPhotoField(fieldName);
        Set<String> allowedExtensions = photoUpload ? PHOTO_EXTENSIONS : DOCUMENT_EXTENSIONS;
        if (!allowedExtensions.contains(extension)) {
            throw new UnsupportedDocumentException(fieldName, unsupportedTypeMessage(fieldName));
        }
        if (!declaredMimeMatches(file.getContentType(), photoUpload)) {
            throw new UnsupportedDocumentException(fieldName, unsupportedTypeMessage(fieldName));
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException exception) {
            throw new UnsupportedDocumentException(fieldName, label(fieldName) + " could not be read.");
        }

        if (content.length == 0) {
            throw new UnsupportedDocumentException(fieldName, label(fieldName) + " is empty.");
        }
        if (content.length > maxSize) {
            throw new DocumentTooLargeException(fieldName, label(fieldName) + " must be 5MB or smaller.");
        }

        DetectedType detectedType = detectType(content);
        if (detectedType == DetectedType.UNKNOWN || !extensionMatches(detectedType, extension)) {
            throw new UnsupportedDocumentException(fieldName, invalidContentMessage(fieldName));
        }
        if (photoUpload != detectedType.photo) {
            throw new UnsupportedDocumentException(fieldName, invalidContentMessage(fieldName));
        }
        if (!declaredMimeMatchesDetectedType(file.getContentType(), detectedType)) {
            throw new UnsupportedDocumentException(fieldName, invalidContentMessage(fieldName));
        }

        verifyActualContent(detectedType, content, fieldName);

        return new ValidatedDocument(
                fieldName,
                originalFilename,
                extension,
                detectedType.contentType,
                content
        );
    }

    private void verifyActualContent(DetectedType detectedType, byte[] content, String fieldName) {
        try {
            switch (detectedType) {
                case PDF -> verifyPdf(content);
                case XLS, XLSX -> verifyWorkbook(content);
                case JPEG, PNG -> verifyImage(content);
                default -> throw new IOException("Unsupported document type");
            }
        } catch (Exception exception) {
            throw new UnsupportedDocumentException(fieldName, malformedContentMessage(fieldName));
        }
    }

    private void verifyPdf(byte[] content) throws IOException {
        try (PDDocument document = Loader.loadPDF(content)) {
            if (document.getNumberOfPages() < 1) {
                throw new IOException("PDF has no pages");
            }
        }
    }

    private void verifyWorkbook(byte[] content) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(content))) {
            if (workbook.getNumberOfSheets() < 1) {
                throw new IOException("Workbook has no sheets");
            }
        }
    }

    private void verifyImage(byte[] content) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(content));
        if (image == null || image.getWidth() < 1 || image.getHeight() < 1) {
            throw new IOException("Image could not be read");
        }
    }

    private DetectedType detectType(byte[] content) {
        if (startsWith(content, PDF_SIGNATURE)) {
            return DetectedType.PDF;
        }
        if (startsWith(content, OLE_SIGNATURE)) {
            return DetectedType.XLS;
        }
        if (startsWith(content, ZIP_SIGNATURE)) {
            return DetectedType.XLSX;
        }
        if (startsWith(content, JPEG_SIGNATURE)) {
            return DetectedType.JPEG;
        }
        if (startsWith(content, PNG_SIGNATURE)) {
            return DetectedType.PNG;
        }
        return DetectedType.UNKNOWN;
    }

    private boolean extensionMatches(DetectedType detectedType, String extension) {
        if (detectedType == DetectedType.JPEG) {
            return extension.equals("jpg") || extension.equals("jpeg");
        }
        return detectedType.extension.equals(extension);
    }

    private boolean startsWith(byte[] content, byte[] signature) {
        if (content.length < signature.length) {
            return false;
        }
        for (int index = 0; index < signature.length; index++) {
            if (content[index] != signature[index]) {
                return false;
            }
        }
        return true;
    }

    private String sanitiseFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "document";
        }
        String normalised = originalFilename.replace('\\', '/');
        int slash = normalised.lastIndexOf('/');
        String name = slash >= 0 ? normalised.substring(slash + 1) : normalised;
        name = name.replaceAll("[\\r\\n]", "").trim();
        if (name.isBlank()) {
            return "document";
        }
        return name.length() > 255 ? name.substring(name.length() - 255) : name;
    }

    private String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private boolean isPhotoField(String fieldName) {
        return "profilePhoto".equals(fieldName);
    }

    private boolean declaredMimeMatches(String contentType, boolean photoUpload) {
        String declared = normaliseMime(contentType);
        if (isGenericMime(declared)) {
            return true;
        }
        return photoUpload ? PHOTO_MIME_TYPES.contains(declared) : DOCUMENT_MIME_TYPES.contains(declared);
    }

    private boolean declaredMimeMatchesDetectedType(String contentType, DetectedType detectedType) {
        String declared = normaliseMime(contentType);
        if (isGenericMime(declared)) {
            return true;
        }
        return detectedType.acceptedMimeTypes.contains(declared);
    }

    private String normaliseMime(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return "";
        }
        int separator = contentType.indexOf(';');
        String value = separator >= 0 ? contentType.substring(0, separator) : contentType;
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isGenericMime(String contentType) {
        return contentType.isEmpty()
                || contentType.equals("application/octet-stream")
                || contentType.equals("binary/octet-stream");
    }

    private String label(String fieldName) {
        return switch (fieldName) {
            case "resume" -> "Resume or CV";
            case "profilePhoto" -> "Profile photograph";
            case "drivingLicenceDocument" -> "Driving licence document";
            default -> "Document";
        };
    }

    private String unsupportedTypeMessage(String fieldName) {
        if (isPhotoField(fieldName)) {
            return "Profile photograph must be a JPG or PNG file.";
        }
        return label(fieldName) + " must be a PDF or Excel file.";
    }

    private String invalidContentMessage(String fieldName) {
        if (isPhotoField(fieldName)) {
            return "Profile photograph is not a valid JPG or PNG file.";
        }
        return label(fieldName) + " is not a valid PDF or Excel file.";
    }

    private String malformedContentMessage(String fieldName) {
        if (isPhotoField(fieldName)) {
            return "Profile photograph is malformed or is not a readable JPG or PNG file.";
        }
        return label(fieldName) + " is malformed or is not a readable PDF or Excel file.";
    }

    private enum DetectedType {
        PDF("pdf", "application/pdf", false, Set.of("application/pdf")),
        XLS("xls", "application/vnd.ms-excel", false, Set.of(
                "application/vnd.ms-excel",
                "application/excel",
                "application/x-excel",
                "application/x-msexcel"
        )),
        XLSX("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", false, Set.of(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        )),
        JPEG("jpg", "image/jpeg", true, Set.of("image/jpeg", "image/jpg")),
        PNG("png", "image/png", true, Set.of("image/png", "image/x-png")),
        UNKNOWN("", "", false, Set.of());

        private final String extension;
        private final String contentType;
        private final boolean photo;
        private final Set<String> acceptedMimeTypes;

        DetectedType(String extension, String contentType, boolean photo, Set<String> acceptedMimeTypes) {
            this.extension = extension;
            this.contentType = contentType;
            this.photo = photo;
            this.acceptedMimeTypes = acceptedMimeTypes;
        }
    }
}
