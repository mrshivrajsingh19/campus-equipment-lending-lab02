package edu.sst.campusequipmentlending.mapper;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class EquipmentItemMapper {

    private final LendingDeskProfileMapper profileMapper;

    public EquipmentItemMapper(LendingDeskProfileMapper profileMapper) {
        this.profileMapper = profileMapper;
    }

    public EquipmentItem toEntity(EquipmentItemCreateRequest request, LendingDeskProfile owner) {
        EquipmentItem item = new EquipmentItem();
        item.setAssetName(request.getAssetName().trim());
        item.setDescription(request.getDescription().trim());
        item.setEquipmentCategories(LendingDeskProfileMapper.normalizeTags(request.getEquipmentCategories()));
        item.setOwner(owner);
        return item;
    }

    public void applyReplace(EquipmentItem target, EquipmentItemReplaceRequest request, LendingDeskProfile owner) {
        target.setAssetName(request.getAssetName().trim());
        target.setDescription(request.getDescription().trim());
        target.setEquipmentCategories(LendingDeskProfileMapper.normalizeTags(request.getEquipmentCategories()));
        target.setOwner(owner);
    }

    public void applyPatch(EquipmentItem target, EquipmentItemPatchRequest request, LendingDeskProfile newOwnerOrNull) {
        if (request.getAssetName() != null) {
            target.setAssetName(request.getAssetName().trim());
        }
        if (request.getDescription() != null) {
            target.setDescription(request.getDescription().trim());
        }
        if (request.getEquipmentCategories() != null) {
            target.setEquipmentCategories(LendingDeskProfileMapper.normalizeTags(request.getEquipmentCategories()));
        }
        if (newOwnerOrNull != null) {
            target.setOwner(newOwnerOrNull);
        }
    }

    public EquipmentItemResponse toResponse(EquipmentItem entity) {
        EquipmentItemResponse response = new EquipmentItemResponse();
        response.setId(entity.getId());
        response.setAssetName(entity.getAssetName());
        response.setDescription(entity.getDescription());
        response.setEquipmentCategories(
                entity.getEquipmentCategories() == null
                        ? List.of()
                        : new ArrayList<>(entity.getEquipmentCategories())
        );
        LendingDeskProfile owner = entity.getOwner();
        if (owner != null) {
            response.setOwnerId(owner.getId());
            response.setOwner(profileMapper.toSummary(owner));
        }
        return response;
    }
}
