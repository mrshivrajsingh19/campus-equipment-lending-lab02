package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Request DTO for partial update of a LendingDeskProfile (PATCH /api/profiles/{id}).
 * Omitted fields and explicit JSON null values leave existing values unchanged.
 */
public class LendingDeskProfilePatchRequest {

    private String deskName;
    private String contactEmail;
    private String equipmentSummary;
    private List<String> supportedCategories;

    public LendingDeskProfilePatchRequest() {
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
    }

    public List<String> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(List<String> supportedCategories) {
        this.supportedCategories = supportedCategories;
    }
}
