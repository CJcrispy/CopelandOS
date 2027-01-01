package com.copelandos.household.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.household.dto.ContactRequest;
import com.copelandos.household.dto.ContactResponse;
import com.copelandos.household.dto.PersonRequest;
import com.copelandos.household.dto.PersonResponse;
import com.copelandos.household.service.HouseholdService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/household")
public class HouseholdController {

    private final HouseholdService householdService;

    public HouseholdController(HouseholdService householdService) {
        this.householdService = householdService;
    }

    @GetMapping("/people")
    public ResponseEntity<ApiResponse<List<PersonResponse>>> listPeople(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(householdService.listPeople(principal)));
    }

    @PostMapping("/people")
    public ResponseEntity<ApiResponse<PersonResponse>> createPerson(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PersonRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(householdService.createPerson(request, principal)));
    }

    @PutMapping("/people/{id}")
    public ResponseEntity<ApiResponse<PersonResponse>> replacePerson(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PersonRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(householdService.replacePerson(id, request, principal)));
    }

    @DeleteMapping("/people/{id}")
    public ResponseEntity<Void> deletePerson(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        householdService.deletePerson(id, principal);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/contacts")
    public ResponseEntity<ApiResponse<List<ContactResponse>>> listContacts(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(householdService.listContacts(principal)));
    }

    @PostMapping("/contacts")
    public ResponseEntity<ApiResponse<ContactResponse>> createContact(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ContactRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(householdService.createContact(request, principal)));
    }

    @PutMapping("/contacts/{id}")
    public ResponseEntity<ApiResponse<ContactResponse>> replaceContact(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ContactRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(householdService.replaceContact(id, request, principal)));
    }

    @DeleteMapping("/contacts/{id}")
    public ResponseEntity<Void> deleteContact(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        householdService.deleteContact(id, principal);
        return ResponseEntity.noContent().build();
    }
}
