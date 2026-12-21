package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lending_desk_profiles")
public class LendingDeskProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "desk_name", nullable = false, length = 120)
    private String deskName;

    @Column(name = "contact_email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "equipment_summary", nullable = false, length = 1000)
    private String equipmentSummary;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "lending_desk_categories", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "category", nullable = false, length = 100)
    private List<String> supportedCategories = new ArrayList<>();

    public LendingDeskProfile() {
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
        if (this.supportedCategories == null) {
            this.supportedCategories = new ArrayList<>();
        } else {
            this.supportedCategories.clear();
        }
        if (supportedCategories != null) {
            this.supportedCategories.addAll(supportedCategories);
        }
    }
}
