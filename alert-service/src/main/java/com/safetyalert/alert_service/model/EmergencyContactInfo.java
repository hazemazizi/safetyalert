package com.safetyalert.alert_service.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Emergency contact information for emergency situations.
 * 
 * Contains contact details for emergency contacts, family members,
 * and other relevant parties to notify during emergencies.
 * 
 * @author MiniMax Agent
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmergencyContactInfo {

    @JsonProperty("primaryContact")
    private Contact primaryContact;

    @JsonProperty("secondaryContacts")
    private List<Contact> secondaryContacts;

    @JsonProperty("familyMembers")
    private List<Contact> familyMembers;

    @JsonProperty("medicalContacts")
    private List<Contact> medicalContacts;

    @JsonProperty("workContacts")
    private List<Contact> workContacts;

    @JsonProperty("notifiedContacts")
    private List<String> notifiedContacts; // Contact IDs that have been notified

    @JsonProperty("autoNotify")
    private Boolean autoNotify = false;

    @JsonProperty("notifyOrder")
    private List<String> notifyOrder; // Order of contacts to notify

    @JsonProperty("preferredContactMethod")
    private String preferredContactMethod; // PHONE, SMS, EMAIL, APP

    @JsonProperty("specialInstructions")
    private String specialInstructions;

    @JsonProperty("accessCode")
    private String accessCode; // For gaining access to location

    @JsonProperty("petInfo")
    private PetInfo petInfo;

    @JsonProperty("keyLocation")
    private String keyLocation; // Where spare keys are located

    @JsonProperty("neighborInfo")
    private Contact neighborInfo;

    // Default constructor
    public EmergencyContactInfo() {
        this.autoNotify = false;
    }

    // Getters and Setters
    public Contact getPrimaryContact() {
        return primaryContact;
    }

    public void setPrimaryContact(Contact primaryContact) {
        this.primaryContact = primaryContact;
    }

    public List<Contact> getSecondaryContacts() {
        return secondaryContacts;
    }

    public void setSecondaryContacts(List<Contact> secondaryContacts) {
        this.secondaryContacts = secondaryContacts;
    }

    public List<Contact> getFamilyMembers() {
        return familyMembers;
    }

    public void setFamilyMembers(List<Contact> familyMembers) {
        this.familyMembers = familyMembers;
    }

    public List<Contact> getMedicalContacts() {
        return medicalContacts;
    }

    public void setMedicalContacts(List<Contact> medicalContacts) {
        this.medicalContacts = medicalContacts;
    }

    public List<Contact> getWorkContacts() {
        return workContacts;
    }

    public void setWorkContacts(List<Contact> workContacts) {
        this.workContacts = workContacts;
    }

    public List<String> getNotifiedContacts() {
        return notifiedContacts;
    }

    public void setNotifiedContacts(List<String> notifiedContacts) {
        this.notifiedContacts = notifiedContacts;
    }

    public Boolean getAutoNotify() {
        return autoNotify;
    }

    public void setAutoNotify(Boolean autoNotify) {
        this.autoNotify = autoNotify;
    }

    public List<String> getNotifyOrder() {
        return notifyOrder;
    }

    public void setNotifyOrder(List<String> notifyOrder) {
        this.notifyOrder = notifyOrder;
    }

    public String getPreferredContactMethod() {
        return preferredContactMethod;
    }

    public void setPreferredContactMethod(String preferredContactMethod) {
        this.preferredContactMethod = preferredContactMethod;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getAccessCode() {
        return accessCode;
    }

    public void setAccessCode(String accessCode) {
        this.accessCode = accessCode;
    }

    public PetInfo getPetInfo() {
        return petInfo;
    }

    public void setPetInfo(PetInfo petInfo) {
        this.petInfo = petInfo;
    }

    public String getKeyLocation() {
        return keyLocation;
    }

    public void setKeyLocation(String keyLocation) {
        this.keyLocation = keyLocation;
    }

    public Contact getNeighborInfo() {
        return neighborInfo;
    }

    public void setNeighborInfo(Contact neighborInfo) {
        this.neighborInfo = neighborInfo;
    }

    // Utility methods
    public boolean hasPrimaryContact() {
        return primaryContact != null;
    }

    public boolean hasSecondaryContacts() {
        return secondaryContacts != null && !secondaryContacts.isEmpty();
    }

    public boolean hasFamilyMembers() {
        return familyMembers != null && !familyMembers.isEmpty();
    }

    public boolean hasMedicalContacts() {
        return medicalContacts != null && !medicalContacts.isEmpty();
    }

    public boolean hasAutoNotifyEnabled() {
        return autoNotify != null && autoNotify;
    }

    public int getTotalContacts() {
        int count = 0;
        if (primaryContact != null) count++;
        if (secondaryContacts != null) count += secondaryContacts.size();
        if (familyMembers != null) count += familyMembers.size();
        if (medicalContacts != null) count += medicalContacts.size();
        if (workContacts != null) count += workContacts.size();
        if (neighborInfo != null) count++;
        return count;
    }

    @Override
    public String toString() {
        return "EmergencyContactInfo{" +
                "hasPrimaryContact=" + hasPrimaryContact() +
                ", hasSecondaryContacts=" + hasSecondaryContacts() +
                ", hasFamilyMembers=" + hasFamilyMembers() +
                ", autoNotify=" + autoNotify +
                ", totalContacts=" + getTotalContacts() +
                '}';
    }

    /**
     * Contact information.
     */
    public static class Contact {
        @JsonProperty("id")
        private String id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("relationship")
        private String relationship; // SPOUSE, PARENT, CHILD, SIBLING, FRIEND, COWORKER, etc.

        @JsonProperty("phone")
        private String phone;

        @JsonProperty("email")
        private String email;

        @JsonProperty("alternatePhone")
        private String alternatePhone;

        @JsonProperty("address")
        private String address;

        @JsonProperty("isEmergency")
        private Boolean isEmergency = false;

        @JsonProperty("canAccessLocation")
        private Boolean canAccessLocation = false;

        @JsonProperty("preferredContactMethod")
        private String preferredContactMethod;

        @JsonProperty("notes")
        private String notes;

        @JsonProperty("availabilityHours")
        private String availabilityHours; // e.g., "9AM-5PM", "24/7"

        public Contact() {
            this.isEmergency = false;
            this.canAccessLocation = false;
        }

        public Contact(String name, String phone, String relationship) {
            this();
            this.name = name;
            this.phone = phone;
            this.relationship = relationship;
        }

        // Getters and Setters
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getRelationship() {
            return relationship;
        }

        public void setRelationship(String relationship) {
            this.relationship = relationship;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getAlternatePhone() {
            return alternatePhone;
        }

        public void setAlternatePhone(String alternatePhone) {
            this.alternatePhone = alternatePhone;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public Boolean getIsEmergency() {
            return isEmergency;
        }

        public void setIsEmergency(Boolean isEmergency) {
            this.isEmergency = isEmergency;
        }

        public Boolean getCanAccessLocation() {
            return canAccessLocation;
        }

        public void setCanAccessLocation(Boolean canAccessLocation) {
            this.canAccessLocation = canAccessLocation;
        }

        public String getPreferredContactMethod() {
            return preferredContactMethod;
        }

        public void setPreferredContactMethod(String preferredContactMethod) {
            this.preferredContactMethod = preferredContactMethod;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public String getAvailabilityHours() {
            return availabilityHours;
        }

        public void setAvailabilityHours(String availabilityHours) {
            this.availabilityHours = availabilityHours;
        }

        // Utility methods
        public boolean hasPhone() {
            return phone != null && !phone.trim().isEmpty();
        }

        public boolean hasEmail() {
            return email != null && !email.trim().isEmpty();
        }

        public boolean canBeContacted() {
            return hasPhone() || hasEmail();
        }

        @Override
        public String toString() {
            return "Contact{" +
                    "name='" + name + '\'' +
                    ", relationship='" + relationship + '\'' +
                    ", phone='" + phone + '\'' +
                    ", isEmergency=" + isEmergency +
                    '}';
        }
    }

    /**
     * Pet information.
     */
    public static class PetInfo {
        @JsonProperty("petType")
        private String petType; // DOG, CAT, BIRD, etc.

        @JsonProperty("breed")
        private String breed;

        @JsonProperty("name")
        private String name;

        @JsonProperty("age")
        private String age;

        @JsonProperty("color")
        private String color;

        @JsonProperty("size")
        private String size; // SMALL, MEDIUM, LARGE

        @JsonProperty("specialNeeds")
        private String specialNeeds;

        @JsonProperty("feedingInstructions")
        private String feedingInstructions;

        @JsonProperty("medication")
        private String medication;

        @JsonProperty("vetContact")
        private String vetContact;

        @JsonProperty("isFriendly")
        private Boolean isFriendly = true;

        @JsonProperty("photoUrls")
        private List<String> photoUrls;

        public PetInfo() {
            this.isFriendly = true;
        }

        public PetInfo(String petType, String name) {
            this();
            this.petType = petType;
            this.name = name;
        }

        // Getters and Setters
        public String getPetType() {
            return petType;
        }

        public void setPetType(String petType) {
            this.petType = petType;
        }

        public String getBreed() {
            return breed;
        }

        public void setBreed(String breed) {
            this.breed = breed;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAge() {
            return age;
        }

        public void setAge(String age) {
            this.age = age;
        }

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }

        public String getSize() {
            return size;
        }

        public void setSize(String size) {
            this.size = size;
        }

        public String getSpecialNeeds() {
            return specialNeeds;
        }

        public void setSpecialNeeds(String specialNeeds) {
            this.specialNeeds = specialNeeds;
        }

        public String getFeedingInstructions() {
            return feedingInstructions;
        }

        public void setFeedingInstructions(String feedingInstructions) {
            this.feedingInstructions = feedingInstructions;
        }

        public String getMedication() {
            return medication;
        }

        public void setMedication(String medication) {
            this.medication = medication;
        }

        public String getVetContact() {
            return vetContact;
        }

        public void setVetContact(String vetContact) {
            this.vetContact = vetContact;
        }

        public Boolean getIsFriendly() {
            return isFriendly;
        }

        public void setIsFriendly(Boolean isFriendly) {
            this.isFriendly = isFriendly;
        }

        public List<String> getPhotoUrls() {
            return photoUrls;
        }

        public void setPhotoUrls(List<String> photoUrls) {
            this.photoUrls = photoUrls;
        }

        @Override
        public String toString() {
            return "PetInfo{" +
                    "petType='" + petType + '\'' +
                    ", name='" + name + '\'' +
                    ", breed='" + breed + '\'' +
                    ", isFriendly=" + isFriendly +
                    '}';
        }
    }
}