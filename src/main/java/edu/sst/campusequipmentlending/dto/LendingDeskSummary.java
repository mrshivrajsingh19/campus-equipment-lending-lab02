package edu.sst.campusequipmentlending.dto;

/**
 * Bounded summary DTO for referencing the owning LendingDeskProfile inside EquipmentItemResponse.
 */
public class LendingDeskSummary {

    private Long id;
    private String deskName;
    private String contactEmail;

    public LendingDeskSummary() {
    }

    public LendingDeskSummary(Long id, String deskName, String contactEmail) {
        this.id = id;
        this.deskName = deskName;
        this.contactEmail = contactEmail;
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
}
