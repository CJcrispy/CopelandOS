package com.copelandos.photos.service;

import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.photos.dto.PhotoResponse;
import com.copelandos.photos.entity.Photo;
import com.copelandos.photos.repository.PhotoRepository;
import com.copelandos.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

// shortcut: photos no longer used by any item are kept, add a cleanup job if the table grows large.
@Service
public class PhotoService {

    public static final int MAX_BYTES = 5 * 1024 * 1024;

    private final PhotoRepository photoRepository;
    private final OwnedContentAccessHelper accessHelper;

    public PhotoService(PhotoRepository photoRepository, OwnedContentAccessHelper accessHelper) {
        this.photoRepository = photoRepository;
        this.accessHelper = accessHelper;
    }

    @Transactional
    public PhotoResponse create(byte[] data, UserPrincipal currentUser) {
        if (data.length > MAX_BYTES) {
            throw new IllegalArgumentException("Photos can be up to 5 MB");
        }
        if (!isJpeg(data)) {
            throw new IllegalArgumentException("Photos must be JPEG images");
        }

        Photo photo = new Photo();
        photo.setData(data);
        photo.setOwner(accessHelper.resolveOwner(currentUser));
        return new PhotoResponse("/api/photos/" + photoRepository.save(photo).getId());
    }

    @Transactional(readOnly = true)
    public byte[] getData(UUID id) {
        return photoRepository.findById(id)
                .map(Photo::getData)
                .orElseThrow(() -> new ResourceNotFoundException("Photo not found"));
    }

    private static boolean isJpeg(byte[] data) {
        return data.length > 3
                && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF;
    }
}
