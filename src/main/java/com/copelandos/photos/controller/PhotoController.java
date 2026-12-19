package com.copelandos.photos.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.photos.dto.PhotoResponse;
import com.copelandos.photos.service.PhotoService;
import com.copelandos.security.UserPrincipal;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.UUID;

/**
 * Reading needs no login because an {@code <img>} tag cannot send the token. The random id is what
 * keeps a photo private: anyone given the full link can open it.
 */
@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    private final PhotoService photoService;

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @PostMapping(consumes = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<ApiResponse<PhotoResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            InputStream body
    ) throws IOException {
        // Reads one byte past the limit, so an oversized upload is refused without loading all of it.
        byte[] data = body.readNBytes(PhotoService.MAX_BYTES + 1);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(photoService.create(data, principal)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> get(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePrivate().immutable())
                .body(photoService.getData(id));
    }
}
