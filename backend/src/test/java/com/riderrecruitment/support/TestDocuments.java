package com.riderrecruitment.support;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class TestDocuments {

    private TestDocuments() {
    }

    public static byte[] pdfBytes() {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create a test PDF.", exception);
        }
    }

    public static byte[] xlsxBytes() {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.createSheet("CV").createRow(0).createCell(0).setCellValue("Rider CV");
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create a test XLSX.", exception);
        }
    }

    public static byte[] xlsBytes() {
        try (HSSFWorkbook workbook = new HSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.createSheet("CV").createRow(0).createCell(0).setCellValue("Rider CV");
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create a test XLS.", exception);
        }
    }

    public static byte[] oversizedPdfBytes() {
        byte[] pdf = pdfBytes();
        byte[] oversized = new byte[(5 * 1024 * 1024) + 1];
        System.arraycopy(pdf, 0, oversized, 0, pdf.length);
        return oversized;
    }

    public static byte[] zipThatIsNotWorkbook() {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream();
             ZipOutputStream zip = new ZipOutputStream(output)) {
            zip.putNextEntry(new ZipEntry("readme.txt"));
            zip.write("not a workbook".getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.finish();
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create a test ZIP.", exception);
        }
    }

    public static byte[] jpegBytes() {
        return imageBytes("jpg", BufferedImage.TYPE_INT_RGB);
    }

    public static byte[] pngBytes() {
        return imageBytes("png", BufferedImage.TYPE_INT_ARGB);
    }

    public static MockMultipartFile pdf(String fieldName, String filename) {
        return new MockMultipartFile(fieldName, filename, "application/pdf", pdfBytes());
    }

    public static MockMultipartFile jpeg(String fieldName, String filename) {
        return new MockMultipartFile(fieldName, filename, "image/jpeg", jpegBytes());
    }

    public static MockMultipartFile png(String fieldName, String filename) {
        return new MockMultipartFile(fieldName, filename, "image/png", pngBytes());
    }

    private static byte[] imageBytes(String format, int imageType) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            BufferedImage image = new BufferedImage(12, 12, imageType);
            if (!ImageIO.write(image, format, output)) {
                throw new IllegalStateException("Unable to create a test " + format + " image.");
            }
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create a test image.", exception);
        }
    }

    public static MockMultipartFile xlsx(String fieldName, String filename) {
        return new MockMultipartFile(
                fieldName,
                filename,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsxBytes()
        );
    }

    public static MockMultipartFile xls(String fieldName, String filename) {
        return new MockMultipartFile(fieldName, filename, "application/vnd.ms-excel", xlsBytes());
    }
}
