package com.portfolio.portfolio.service;

import com.portfolio.portfolio.exception.BadRequestException;
import com.portfolio.portfolio.exception.ResourceNotFoundException;
import com.portfolio.portfolio.entity.StoredFile;
import com.portfolio.portfolio.repository.StoredFileRepository;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileService {

    /** Le SVG est exclu : il peut contenir du JavaScript. */
    private static final Set<String> ALLOWED =
            Set.of("image/jpeg", "image/png", "image/webp", "image/gif", "application/pdf");

    private final StoredFileRepository files;

    @Transactional
    public UUID save(MultipartFile upload) throws IOException {
        String type = upload.getContentType();
        if (upload.isEmpty() || type == null || !ALLOWED.contains(type)) {
            throw new BadRequestException("Formats acceptés : JPEG, PNG, WebP, GIF et PDF");
        }
        StoredFile file = new StoredFile();
        file.setContentType(type);
        file.setData(upload.getBytes());
        return files.save(file).getId();
    }

    @Transactional(readOnly = true)
    public StoredFile get(UUID id) {
        return files.findById(id).orElseThrow(ResourceNotFoundException::new);
    }
}
