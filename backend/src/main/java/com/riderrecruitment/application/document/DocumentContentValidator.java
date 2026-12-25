package com.riderrecruitment.application.document;

import org.springframework.web.multipart.MultipartFile;

public interface DocumentContentValidator {

    ValidatedDocument validate(MultipartFile file, String fieldName);
}
