package com.example.demo.service;

import com.example.demo.dto.AttachmentResponse;
import com.example.demo.model.LoanApplication;
import com.example.demo.model.LoanAttachment;
import com.example.demo.model.User;
import com.example.demo.repository.LoanApplicationRepository;
import com.example.demo.repository.LoanAttachmentRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

  private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
    "application/pdf",
    "image/png",
    "image/jpeg"
  );

  private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpg", "jpeg");

  private final LoanApplicationRepository loanRepo;
  private final LoanAttachmentRepository attachmentRepo;
  private final UserRepository userRepo;

  @Value("${app.upload.root-dir:./storage/attachments}")
  private String uploadRootDir;

  @Value("${app.upload.max-file-size-bytes:5242880}")
  private long maxFileSizeBytes;

  public AttachmentResponse upload(Long applicationId, MultipartFile file, String actorEmail) {
    LoanApplication application = loanRepo.findById(applicationId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));

    User actor = userRepo.findByEmailIgnoreCase(actorEmail)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

    validateFile(file);

    String originalFileName = sanitizeFileName(file.getOriginalFilename());
    String extension = getExtension(originalFileName);
    String storedName = UUID.randomUUID() + "." + extension;

    Path root = Path.of(uploadRootDir).toAbsolutePath().normalize();
    Path target = root.resolve(storedName).normalize();

    if (!target.startsWith(root)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ruta de archivo invalida");
    }

    try {
      Files.createDirectories(root);
      try (InputStream input = file.getInputStream()) {
        Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el archivo");
    }

    LoanAttachment attachment = new LoanAttachment();
    attachment.setApplication(application);
    attachment.setUploadedBy(actor);
    attachment.setOriginalFileName(originalFileName);
    attachment.setStoredFileName(storedName);
    attachment.setContentType(file.getContentType());
    attachment.setSizeBytes(file.getSize());

    return toResponse(attachmentRepo.save(attachment));
  }

  public List<AttachmentResponse> listByApplication(Long applicationId) {
    if (!loanRepo.existsById(applicationId)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada");
    }

    return attachmentRepo.findByApplicationIdOrderByCreatedAtDesc(applicationId)
      .stream()
      .map(this::toResponse)
      .toList();
  }

  public DownloadPayload download(Long attachmentId) {
    LoanAttachment attachment = attachmentRepo.findById(attachmentId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Archivo no encontrado"));

    Path root = Path.of(uploadRootDir).toAbsolutePath().normalize();
    Path filePath = root.resolve(attachment.getStoredFileName()).normalize();

    if (!filePath.startsWith(root) || !Files.exists(filePath)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Archivo no encontrado");
    }

    try {
      byte[] bytes = Files.readAllBytes(filePath);
      return new DownloadPayload(
        attachment.getOriginalFileName(),
        attachment.getContentType(),
        bytes
      );
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo leer el archivo");
    }
  }

  private void validateFile(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes enviar un archivo");
    }

    if (file.getSize() > maxFileSizeBytes) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo excede el tamano maximo permitido");
    }

    String contentType = file.getContentType();
    if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de archivo no permitido");
    }

    String originalFileName = sanitizeFileName(file.getOriginalFilename());
    String extension = getExtension(originalFileName);
    if (!ALLOWED_EXTENSIONS.contains(extension)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Extension de archivo no permitida");
    }

    // Basic file-signature checks for supported formats.
    try {
      byte[] header = file.getInputStream().readNBytes(8);
      if ("application/pdf".equals(contentType) && !startsWith(header, new byte[]{0x25, 0x50, 0x44, 0x46})) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo no coincide con PDF valido");
      }
      if ("image/png".equals(contentType) && !startsWith(header, new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47})) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo no coincide con PNG valido");
      }
      if ("image/jpeg".equals(contentType) && !startsWith(header, new byte[]{(byte) 0xFF, (byte) 0xD8})) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo no coincide con JPEG valido");
      }
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo validar el archivo");
    }
  }

  private boolean startsWith(byte[] source, byte[] prefix) {
    if (source.length < prefix.length) {
      return false;
    }
    for (int i = 0; i < prefix.length; i++) {
      if (source[i] != prefix[i]) {
        return false;
      }
    }
    return true;
  }

  private String sanitizeFileName(String original) {
    String name = original == null ? "file" : original;
    name = name.replace("\\", "_").replace("/", "_").trim();
    if (name.isBlank()) {
      name = "file";
    }
    return name;
  }

  private String getExtension(String fileName) {
    int idx = fileName.lastIndexOf('.');
    if (idx < 0 || idx == fileName.length() - 1) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo sin extension valida");
    }
    return fileName.substring(idx + 1).toLowerCase();
  }

  private AttachmentResponse toResponse(LoanAttachment attachment) {
    return new AttachmentResponse(
      attachment.getId(),
      attachment.getOriginalFileName(),
      attachment.getContentType(),
      attachment.getSizeBytes(),
      attachment.getUploadedBy().getEmail(),
      attachment.getCreatedAt()
    );
  }

  public record DownloadPayload(String fileName, String contentType, byte[] content) {}
}
