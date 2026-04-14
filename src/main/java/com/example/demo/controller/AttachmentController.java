package com.example.demo.controller;

import com.example.demo.dto.AttachmentResponse;
import com.example.demo.service.AttachmentService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
public class AttachmentController {

  private final AttachmentService attachmentService;

  @PostMapping(value = "/api/applications/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @PreAuthorize("hasAnyRole('ANALYST','ADMIN')")
  public ResponseEntity<AttachmentResponse> upload(
    @PathVariable @Min(1) Long id,
    @RequestPart("file") MultipartFile file,
    Authentication auth
  ) {
    return ResponseEntity.ok(attachmentService.upload(id, file, auth.getName()));
  }

  @GetMapping("/api/applications/{id}/attachments")
  @PreAuthorize("hasAnyRole('ANALYST','ADMIN')")
  public ResponseEntity<List<AttachmentResponse>> list(
    @PathVariable @Min(1) Long id
  ) {
    return ResponseEntity.ok(attachmentService.listByApplication(id));
  }

  @GetMapping("/api/attachments/{id}/download")
  @PreAuthorize("hasAnyRole('ANALYST','ADMIN')")
  public ResponseEntity<ByteArrayResource> download(
    @PathVariable @Min(1) Long id
  ) {
    AttachmentService.DownloadPayload payload = attachmentService.download(id);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.parseMediaType(payload.contentType()));
    headers.setContentDisposition(ContentDisposition.attachment().filename(payload.fileName()).build());

    return ResponseEntity.ok()
      .headers(headers)
      .contentLength(payload.content().length)
      .body(new ByteArrayResource(payload.content()));
  }
}
