package com.copelandos.household.service;

import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.common.specification.VisibilitySpecification;
import com.copelandos.household.dto.ContactRequest;
import com.copelandos.household.dto.ContactResponse;
import com.copelandos.household.dto.PersonRequest;
import com.copelandos.household.dto.PersonResponse;
import com.copelandos.household.entity.Contact;
import com.copelandos.household.entity.Person;
import com.copelandos.household.repository.ContactRepository;
import com.copelandos.household.repository.PersonRepository;
import com.copelandos.security.UserPrincipal;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * People and contacts for the household command center. Records are FAMILY by default and can never be PUBLIC.
 */
@Service
public class HouseholdService {

    private static final Sort BY_NAME = Sort.by("name");

    private final PersonRepository personRepository;
    private final ContactRepository contactRepository;
    private final OwnedContentAccessHelper accessHelper;

    public HouseholdService(
            PersonRepository personRepository,
            ContactRepository contactRepository,
            OwnedContentAccessHelper accessHelper
    ) {
        this.personRepository = personRepository;
        this.contactRepository = contactRepository;
        this.accessHelper = accessHelper;
    }

    @Transactional(readOnly = true)
    public List<PersonResponse> listPeople(UserPrincipal currentUser) {
        return personRepository.findAll(VisibilitySpecification.<Person>visibleTo(currentUser), BY_NAME).stream()
                .map(PersonResponse::from)
                .toList();
    }

    @Transactional
    public PersonResponse createPerson(PersonRequest request, UserPrincipal currentUser) {
        Person person = new Person();
        person.setOwner(accessHelper.resolveOwner(currentUser));
        apply(request, person);
        return PersonResponse.from(personRepository.saveAndFlush(person));
    }

    @Transactional
    public PersonResponse replacePerson(UUID id, PersonRequest request, UserPrincipal currentUser) {
        Person person = findPersonOrThrow(id);
        accessHelper.assertCanModify(currentUser, person);
        apply(request, person);
        return PersonResponse.from(personRepository.saveAndFlush(person));
    }

    /** The person's contacts are kept and become household contacts (ON DELETE SET NULL). */
    @Transactional
    public void deletePerson(UUID id, UserPrincipal currentUser) {
        Person person = findPersonOrThrow(id);
        accessHelper.assertCanModify(currentUser, person);
        personRepository.delete(person);
    }

    @Transactional(readOnly = true)
    public List<ContactResponse> listContacts(UserPrincipal currentUser) {
        return contactRepository.findAll(VisibilitySpecification.<Contact>visibleTo(currentUser), BY_NAME).stream()
                .map(ContactResponse::from)
                .toList();
    }

    @Transactional
    public ContactResponse createContact(ContactRequest request, UserPrincipal currentUser) {
        Contact contact = new Contact();
        contact.setOwner(accessHelper.resolveOwner(currentUser));
        apply(request, contact, currentUser);
        return ContactResponse.from(contactRepository.saveAndFlush(contact));
    }

    @Transactional
    public ContactResponse replaceContact(UUID id, ContactRequest request, UserPrincipal currentUser) {
        Contact contact = findContactOrThrow(id);
        accessHelper.assertCanModify(currentUser, contact);
        apply(request, contact, currentUser);
        return ContactResponse.from(contactRepository.saveAndFlush(contact));
    }

    @Transactional
    public void deleteContact(UUID id, UserPrincipal currentUser) {
        Contact contact = findContactOrThrow(id);
        accessHelper.assertCanModify(currentUser, contact);
        contactRepository.delete(contact);
    }

    private void apply(PersonRequest request, Person person) {
        person.setName(request.name().trim());
        person.setBirthDate(request.birthDate());
        person.setNotes(blankToNull(request.notes()));
        person.setVisibility(householdVisibility(request.visibility()));
    }

    private void apply(ContactRequest request, Contact contact, UserPrincipal currentUser) {
        UUID personId = request.personId();
        // An unchanged link stays valid even if that person has since been made private.
        if (personId != null && !personId.equals(contact.getPersonId())) {
            Person person = findPersonOrThrow(personId);
            accessHelper.assertCanView(currentUser, person, person.getVisibility());
        }
        contact.setPersonId(personId);
        contact.setName(request.name().trim());
        contact.setCategory(request.category());
        contact.setOrganization(blankToNull(request.organization()));
        contact.setPhone(blankToNull(request.phone()));
        contact.setEmail(blankToNull(request.email()));
        contact.setAddress(blankToNull(request.address()));
        contact.setNotes(blankToNull(request.notes()));
        contact.setVisibility(householdVisibility(request.visibility()));
    }

    private static Visibility householdVisibility(Visibility requested) {
        if (requested == Visibility.PUBLIC) {
            throw new IllegalArgumentException("Household records cannot be public");
        }
        return requested != null ? requested : Visibility.FAMILY;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Person findPersonOrThrow(UUID id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found"));
    }

    private Contact findContactOrThrow(UUID id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
    }
}
