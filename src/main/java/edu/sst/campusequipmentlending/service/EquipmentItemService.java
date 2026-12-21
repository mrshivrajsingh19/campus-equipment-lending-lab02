package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.mapper.EquipmentItemMapper;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EquipmentItemService {

    private final EquipmentItemRepository equipmentItemRepository;
    private final LendingDeskProfileRepository profileRepository;
    private final EquipmentItemMapper equipmentItemMapper;

    public EquipmentItemService(
            EquipmentItemRepository equipmentItemRepository,
            LendingDeskProfileRepository profileRepository,
            EquipmentItemMapper equipmentItemMapper
    ) {
        this.equipmentItemRepository = equipmentItemRepository;
        this.profileRepository = profileRepository;
        this.equipmentItemMapper = equipmentItemMapper;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        requireNonBlank(request.getAssetName(), "assetName");
        requireNonBlank(request.getDescription(), "description");
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }

        LendingDeskProfile owner = resolveOwner(request.getOwnerId());
        EquipmentItem item = equipmentItemMapper.toEntity(request, owner);
        EquipmentItem saved = equipmentItemRepository.saveAndFlush(item);
        return equipmentItemMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAll() {
        return equipmentItemRepository.findAll()
                .stream()
                .map(equipmentItemMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        EquipmentItem item = equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));
        return equipmentItemMapper.toResponse(item);
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        EquipmentItem existing = equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));

        requireNonBlank(request.getAssetName(), "assetName");
        requireNonBlank(request.getDescription(), "description");
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }

        LendingDeskProfile owner = resolveOwner(request.getOwnerId());
        equipmentItemMapper.applyReplace(existing, request, owner);
        EquipmentItem saved = equipmentItemRepository.saveAndFlush(existing);
        return equipmentItemMapper.toResponse(saved);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        EquipmentItem existing = equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));

        if (request.getAssetName() != null && request.getAssetName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "assetName must not be blank");
        }
        if (request.getDescription() != null && request.getDescription().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "description must not be blank");
        }

        LendingDeskProfile newOwner = null;
        if (request.getOwnerId() != null) {
            newOwner = resolveOwner(request.getOwnerId());
        }

        equipmentItemMapper.applyPatch(existing, request, newOwner);
        EquipmentItem saved = equipmentItemRepository.saveAndFlush(existing);
        return equipmentItemMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag query parameter must not be blank");
        }
        return equipmentItemRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(equipmentItemMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lending desk profile not found with id: " + ownerId
            );
        }
        return equipmentItemRepository.findByOwner_Id(ownerId)
                .stream()
                .map(equipmentItemMapper::toResponse)
                .toList();
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
    }

    private LendingDeskProfile resolveOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owning lending desk profile not found with id: " + ownerId
                ));
    }
}
