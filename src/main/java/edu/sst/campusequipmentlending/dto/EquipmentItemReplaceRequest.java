package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Request DTO for full replacement of an EquipmentItem (PUT /api/listings/{id}).
 * Omitted optional equipmentCategories are cleared to an empty list.
 */
public class EquipmentItemReplaceRequest {

    private String assetName;
    private String description;
    private List<String> equipmentCategories;
    private Long ownerId;

    public EquipmentItemReplaceRequest() {
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getEquipmentCategories() {
        return equipmentCategories;
    }

    public void setEquipmentCategories(List<String> equipmentCategories) {
        this.equipmentCategories = equipmentCategories;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
