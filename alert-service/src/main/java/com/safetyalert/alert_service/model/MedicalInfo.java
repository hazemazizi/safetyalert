package com.safetyalert.alert_service.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Medical information associated with emergencies.
 * 
 * Contains medical details relevant to emergency response
 * including allergies, medications, conditions, and medical history.
 * 
 * @author MiniMax Agent
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MedicalInfo {

    @JsonProperty("allergies")
    private List<String> allergies;

    @JsonProperty("medications")
    private List<String> medications;

    @JsonProperty("medicalConditions")
    private List<String> medicalConditions;

    @JsonProperty("bloodType")
    private String bloodType; // A+, A-, B+, B-, AB+, AB-, O+, O-

    @JsonProperty("height")
    private Double height; // cm

    @JsonProperty("weight")
    private Double weight; // kg

    @JsonProperty("age")
    private Integer age;

    @JsonProperty("gender")
    private String gender; // MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY

    @JsonProperty("organDonor")
    private Boolean organDonor;

    @JsonProperty("medicalNotes")
    private String medicalNotes;

    @JsonProperty("emergencyMedications")
    private List<EmergencyMedication> emergencyMedications;

    @JsonProperty("medicalDevices")
    private List<MedicalDevice> medicalDevices;

    @JsonProperty("physicianContact")
    private String physicianContact;

    @JsonProperty("insuranceInfo")
    private String insuranceInfo;

    @JsonProperty("isDNR")
    private Boolean isDNR; // Do Not Resuscitate

    @JsonProperty("isIntubated")
    private Boolean isIntubated;

    @JsonProperty("mobilityAid")
    private String mobilityAid; // WHEELCHAIR, CANE, WALKER, etc.

    // Default constructor
    public MedicalInfo() {
    }

    // Getters and Setters
    public List<String> getAllergies() {
        return allergies;
    }

    public void setAllergies(List<String> allergies) {
        this.allergies = allergies;
    }

    public List<String> getMedications() {
        return medications;
    }

    public void setMedications(List<String> medications) {
        this.medications = medications;
    }

    public List<String> getMedicalConditions() {
        return medicalConditions;
    }

    public void setMedicalConditions(List<String> medicalConditions) {
        this.medicalConditions = medicalConditions;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Boolean getOrganDonor() {
        return organDonor;
    }

    public void setOrganDonor(Boolean organDonor) {
        this.organDonor = organDonor;
    }

    public String getMedicalNotes() {
        return medicalNotes;
    }

    public void setMedicalNotes(String medicalNotes) {
        this.medicalNotes = medicalNotes;
    }

    public List<EmergencyMedication> getEmergencyMedications() {
        return emergencyMedications;
    }

    public void setEmergencyMedications(List<EmergencyMedication> emergencyMedications) {
        this.emergencyMedications = emergencyMedications;
    }

    public List<MedicalDevice> getMedicalDevices() {
        return medicalDevices;
    }

    public void setMedicalDevices(List<MedicalDevice> medicalDevices) {
        this.medicalDevices = medicalDevices;
    }

    public String getPhysicianContact() {
        return physicianContact;
    }

    public void setPhysicianContact(String physicianContact) {
        this.physicianContact = physicianContact;
    }

    public String getInsuranceInfo() {
        return insuranceInfo;
    }

    public void setInsuranceInfo(String insuranceInfo) {
        this.insuranceInfo = insuranceInfo;
    }

    public Boolean getIsDNR() {
        return isDNR;
    }

    public void setIsDNR(Boolean isDNR) {
        this.isDNR = isDNR;
    }

    public Boolean getIsIntubated() {
        return isIntubated;
    }

    public void setIsIntubated(Boolean isIntubated) {
        this.isIntubated = isIntubated;
    }

    public String getMobilityAid() {
        return mobilityAid;
    }

    public void setMobilityAid(String mobilityAid) {
        this.mobilityAid = mobilityAid;
    }

    // Utility methods
    public boolean hasAllergies() {
        return allergies != null && !allergies.isEmpty();
    }

    public boolean hasMedications() {
        return medications != null && !medications.isEmpty();
    }

    public boolean hasMedicalConditions() {
        return medicalConditions != null && !medicalConditions.isEmpty();
    }

    public boolean hasEmergencyMedications() {
        return emergencyMedications != null && !emergencyMedications.isEmpty();
    }

    @Override
    public String toString() {
        return "MedicalInfo{" +
                "bloodType='" + bloodType + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", allergies=" + allergies +
                ", hasMedications=" + hasMedications() +
                '}';
    }

    /**
     * Emergency medication information.
     */
    public static class EmergencyMedication {
        @JsonProperty("name")
        private String name;

        @JsonProperty("dosage")
        private String dosage;

        @JsonProperty("frequency")
        private String frequency;

        @JsonProperty("reason")
        private String reason;

        @JsonProperty("lastTaken")
        private String lastTaken;

        public EmergencyMedication() {
        }

        public EmergencyMedication(String name, String dosage, String reason) {
            this.name = name;
            this.dosage = dosage;
            this.reason = reason;
        }

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDosage() {
            return dosage;
        }

        public void setDosage(String dosage) {
            this.dosage = dosage;
        }

        public String getFrequency() {
            return frequency;
        }

        public void setFrequency(String frequency) {
            this.frequency = frequency;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public String getLastTaken() {
            return lastTaken;
        }

        public void setLastTaken(String lastTaken) {
            this.lastTaken = lastTaken;
        }
    }

    /**
     * Medical device information.
     */
    public static class MedicalDevice {
        @JsonProperty("type")
        private String type; // PACEMAKER, INSULIN_PUMP, OXYGEN_TANK, etc.

        @JsonProperty("manufacturer")
        private String manufacturer;

        @JsonProperty("model")
        private String model;

        @JsonProperty("serialNumber")
        private String serialNumber;

        @JsonProperty("implantDate")
        private String implantDate;

        @JsonProperty("notes")
        private String notes;

        public MedicalDevice() {
        }

        public MedicalDevice(String type, String manufacturer, String model) {
            this.type = type;
            this.manufacturer = manufacturer;
            this.model = model;
        }

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getManufacturer() {
            return manufacturer;
        }

        public void setManufacturer(String manufacturer) {
            this.manufacturer = manufacturer;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getSerialNumber() {
            return serialNumber;
        }

        public void setSerialNumber(String serialNumber) {
            this.serialNumber = serialNumber;
        }

        public String getImplantDate() {
            return implantDate;
        }

        public void setImplantDate(String implantDate) {
            this.implantDate = implantDate;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}