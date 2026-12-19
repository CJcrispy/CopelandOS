package com.copelandos.colognes.service;

import com.copelandos.colognes.dto.CologneRequest;
import com.copelandos.colognes.dto.CologneResponse;
import com.copelandos.colognes.entity.Cologne;
import com.copelandos.colognes.repository.CologneRepository;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.common.specification.VisibilitySpecification;
import com.copelandos.security.UserPrincipal;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CologneService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final CologneRepository cologneRepository;
    private final OwnedContentAccessHelper accessHelper;

    public CologneService(CologneRepository cologneRepository, OwnedContentAccessHelper accessHelper) {
        this.cologneRepository = cologneRepository;
        this.accessHelper = accessHelper;
    }

    // shortcut: returns every bottle at once, add pages if anyone owns several hundred.
    @Transactional(readOnly = true)
    public List<CologneResponse> list(UserPrincipal currentUser) {
        return cologneRepository.findAll(VisibilitySpecification.<Cologne>visibleTo(currentUser), NEWEST_FIRST).stream()
                .map(CologneResponse::from)
                .toList();
    }

    @Transactional
    public CologneResponse create(CologneRequest request, UserPrincipal currentUser) {
        Cologne cologne = new Cologne();
        cologne.setOwner(accessHelper.resolveOwner(currentUser));
        apply(request, cologne);
        return CologneResponse.from(cologneRepository.saveAndFlush(cologne));
    }

    @Transactional
    public CologneResponse replace(UUID id, CologneRequest request, UserPrincipal currentUser) {
        Cologne cologne = findOrThrow(id);
        accessHelper.assertCanModify(currentUser, cologne);
        apply(request, cologne);
        return CologneResponse.from(cologneRepository.saveAndFlush(cologne));
    }

    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        Cologne cologne = findOrThrow(id);
        accessHelper.assertCanModify(currentUser, cologne);
        cologneRepository.delete(cologne);
    }

    private static void apply(CologneRequest request, Cologne cologne) {
        cologne.setName(request.name().trim());
        cologne.setHouse(request.house());
        cologne.setImageUrl(request.imageUrl());
        cologne.setColor(request.color());
        cologne.setTopNotes(request.topNotes());
        cologne.setHeartNotes(request.heartNotes());
        cologne.setBaseNotes(request.baseNotes());
        cologne.getSeasons().clear();
        if (request.seasons() != null) {
            cologne.getSeasons().addAll(request.seasons());
        }
        cologne.setSizeMl(request.sizeMl());
        cologne.setRemainingPercent(request.remainingPercent());
        cologne.setRating(request.rating());
        cologne.setVisibility(request.visibility() != null ? request.visibility() : Visibility.PRIVATE);
    }

    private Cologne findOrThrow(UUID id) {
        return cologneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cologne not found"));
    }
}
