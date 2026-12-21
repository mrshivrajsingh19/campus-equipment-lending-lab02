package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Response DTO representing an EquipmentItem listing.
 */
public class EquipmentItemResponse {

    private Long id;
    private String assetName;
    private String description;
    private List<String> equipmentCategories;
    private Long ownerId;
    private LendingDeskSummary owner;

    public EquipmentItemResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LendingDeskSummary getOwner() {
        return owner;
    }

    public void setOwner(LendingDeskSummary owner) {
        this.owner = owner;
    }
}
