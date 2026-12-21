package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Response DTO representing a LendingDeskProfile.
 */
public class LendingDeskProfileResponse {

    private Long id;
    private String deskName;
    private String contactEmail;
    private String equipmentSummary;
    private List<String> supportedCategories;

    public LendingDeskProfileResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
