package com.riderrecruitment.infrastructure.file;

import com.riderrecruitment.application.exception.DocumentTooLargeException;
import com.riderrecruitment.application.exception.UnsupportedDocumentException;
import com.riderrecruitment.infrastructure.storage.DocumentProperties;
import com.riderrecruitment.support.TestDocuments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SignatureDocumentContentValidatorTest {

    private SignatureDocumentContentValidator validator;

    @BeforeEach
    void setUp() {
        validator = new SignatureDocumentContentValidator(new DocumentProperties());
    }

    @Test
    void acceptsPdfXlsAndXlsxContent() {
        assertThat(validator.validate(TestDocuments.pdf("resume", "cv.pdf"), "resume").fileExtension())
                .isEqualTo("pdf");
        assertThat(validator.validate(TestDocuments.xls("resume", "cv.xls"), "resume").fileExtension())
                .isEqualTo("xls");
        assertThat(validator.validate(TestDocuments.xlsx("resume", "cv.xlsx"), "resume").fileExtension())
                .isEqualTo("xlsx");
    }

    @Test
    void acceptsJpgAndPngProfilePhotographs() {
        assertThat(validator.validate(TestDocuments.jpeg("profilePhoto", "photo.jpg"), "profilePhoto").fileExtension())
                .isEqualTo("jpg");
        assertThat(validator.validate(TestDocuments.jpeg("profilePhoto", "photo.jpeg"), "profilePhoto").contentType())
                .isEqualTo("image/jpeg");
        assertThat(validator.validate(TestDocuments.png("profilePhoto", "photo.png"), "profilePhoto").fileExtension())
                .isEqualTo("png");
    }

    @Test
    void rejectsPdfResumeUsedAsProfilePhotographAndPhotoUsedAsResume() {
        assertThatThrownBy(() -> validator.validate(TestDocuments.pdf("profilePhoto", "photo.pdf"), "profilePhoto"))
                .isInstanceOf(UnsupportedDocumentException.class);
        assertThatThrownBy(() -> validator.validate(TestDocuments.jpeg("resume", "cv.jpg"), "resume"))
                .isInstanceOf(UnsupportedDocumentException.class);
    }

    @Test
    void rejectsUnsupportedExtensionsAndMismatchedSignatures() {
        MockMultipartFile textFile = new MockMultipartFile(
                "resume",
                "cv.txt",
                "text/plain",
                "plain text".getBytes(StandardCharsets.UTF_8)
        );
        MockMultipartFile renamedPdf = new MockMultipartFile(
                "resume",
                "cv.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                TestDocuments.pdfBytes()
        );

        assertThatThrownBy(() -> validator.validate(textFile, "resume"))
                .isInstanceOf(UnsupportedDocumentException.class);
        assertThatThrownBy(() -> validator.validate(renamedPdf, "resume"))
                .isInstanceOf(UnsupportedDocumentException.class);
    }

    @Test
    void rejectsMalformedWorkbookContent() {
        MockMultipartFile fakeXlsx = new MockMultipartFile(
                "resume",
                "cv.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                TestDocuments.zipThatIsNotWorkbook()
        );

        assertThatThrownBy(() -> validator.validate(fakeXlsx, "resume"))
                .isInstanceOf(UnsupportedDocumentException.class);
    }

    @Test
    void rejectsDeclaredMimeTypeThatDoesNotMatchTheFile() {
        MockMultipartFile mismatched = new MockMultipartFile(
                "resume",
                "cv.pdf",
                "image/jpeg",
                TestDocuments.pdfBytes()
        );

        assertThatThrownBy(() -> validator.validate(mismatched, "resume"))
                .isInstanceOf(UnsupportedDocumentException.class);
    }

    @Test
    void rejectsOversizedFiles() {
        MockMultipartFile oversized = new MockMultipartFile(
                "resume",
                "cv.pdf",
                "application/pdf",
                TestDocuments.oversizedPdfBytes()
        );

        assertThatThrownBy(() -> validator.validate(oversized, "resume"))
                .isInstanceOf(DocumentTooLargeException.class);
    }
}
