package edu.sst.campusequipmentlending.mapper;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.dto.LendingDeskSummary;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class LendingDeskProfileMapper {

    public LendingDeskProfile toEntity(LendingDeskProfileCreateRequest request) {
        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(request.getDeskName().trim());
        profile.setEmail(request.getContactEmail().trim());
        profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        profile.setSupportedCategories(normalizeTags(request.getSupportedCategories()));
        return profile;
    }

    public void applyReplace(LendingDeskProfile target, LendingDeskProfileReplaceRequest request) {
        target.setDeskName(request.getDeskName().trim());
        target.setEmail(request.getContactEmail().trim());
        target.setEquipmentSummary(request.getEquipmentSummary().trim());
        target.setSupportedCategories(normalizeTags(request.getSupportedCategories()));
    }

    public void applyPatch(LendingDeskProfile target, LendingDeskProfilePatchRequest request) {
        if (request.getDeskName() != null) {
            target.setDeskName(request.getDeskName().trim());
        }
        if (request.getContactEmail() != null) {
            target.setEmail(request.getContactEmail().trim());
        }
        if (request.getEquipmentSummary() != null) {
            target.setEquipmentSummary(request.getEquipmentSummary().trim());
        }
        if (request.getSupportedCategories() != null) {
            target.setSupportedCategories(normalizeTags(request.getSupportedCategories()));
        }
    }

    public LendingDeskProfileResponse toResponse(LendingDeskProfile entity) {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse();
        response.setId(entity.getId());
        response.setDeskName(entity.getDeskName());
        response.setContactEmail(entity.getEmail());
        response.setEquipmentSummary(entity.getEquipmentSummary());
        response.setSupportedCategories(
                entity.getSupportedCategories() == null
                        ? List.of()
                        : new ArrayList<>(entity.getSupportedCategories())
        );
        return response;
    }

    public LendingDeskSummary toSummary(LendingDeskProfile entity) {
        return new LendingDeskSummary(entity.getId(), entity.getDeskName(), entity.getEmail());
    }

    public static List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return new ArrayList<>();
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String tag : tags) {
            if (tag != null && !tag.isBlank()) {
                unique.add(tag.trim());
            }
        }
        return new ArrayList<>(unique);
    }
}
