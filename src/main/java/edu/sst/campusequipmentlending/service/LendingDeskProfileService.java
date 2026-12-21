package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.mapper.LendingDeskProfileMapper;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profileRepository;
    private final LendingDeskProfileMapper profileMapper;

    public LendingDeskProfileService(
            LendingDeskProfileRepository profileRepository,
            LendingDeskProfileMapper profileMapper
    ) {
        this.profileRepository = profileRepository;
        this.profileMapper = profileMapper;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        requireNonBlank(request.getDeskName(), "deskName");
        String email = requireValidEmail(request.getContactEmail());
        requireNonBlank(request.getEquipmentSummary(), "equipmentSummary");

        if (profileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A lending desk with this contact email already exists");
        }

        LendingDeskProfile entity = profileMapper.toEntity(request);
        LendingDeskProfile saved = profileRepository.saveAndFlush(entity);
        return profileMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll()
                .stream()
                .map(profileMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        LendingDeskProfile entity = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));
        return profileMapper.toResponse(entity);
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        LendingDeskProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));

        requireNonBlank(request.getDeskName(), "deskName");
        String email = requireValidEmail(request.getContactEmail());
        requireNonBlank(request.getEquipmentSummary(), "equipmentSummary");
        checkEmailConflict(email, id);

        profileMapper.applyReplace(existing, request);
        LendingDeskProfile saved = profileRepository.saveAndFlush(existing);
        return profileMapper.toResponse(saved);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        LendingDeskProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));

        if (request.getDeskName() != null && request.getDeskName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deskName must not be blank");
        }
        if (request.getContactEmail() != null) {
            String email = requireValidEmail(request.getContactEmail());
            checkEmailConflict(email, id);
        }
        if (request.getEquipmentSummary() != null && request.getEquipmentSummary().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "equipmentSummary must not be blank");
        }

        profileMapper.applyPatch(existing, request);
        LendingDeskProfile saved = profileRepository.saveAndFlush(existing);
        return profileMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag query parameter must not be blank");
        }
        return profileRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(profileMapper::toResponse)
                .toList();
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
    }

    private String requireValidEmail(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "contactEmail is required");
        }
        String trimmed = rawEmail.trim();
        int atIndex = trimmed.indexOf('@');
        if (atIndex <= 0 || atIndex == trimmed.length() - 1 || trimmed.contains(" ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "contactEmail must be a valid email address");
        }
        return trimmed;
    }

    private void checkEmailConflict(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email)
                .filter(found -> !found.getId().equals(currentId))
                .ifPresent(conflict -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "A lending desk with this contact email already exists"
                    );
                });
    }
}
