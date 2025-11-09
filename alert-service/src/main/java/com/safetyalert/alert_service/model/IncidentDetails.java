package com.safetyalert.alert_service.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Incident details for emergency situations.
 * 
 * Contains detailed information about the incident including
 * cause, impact, witnesses, witnesses, and follow-up actions.
 * 
 * @author MiniMax Agent
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IncidentDetails {

    @JsonProperty("incidentType")
    private String incidentType; // ACCIDENT, ASSAULT, BURGLARY, FIRE, FLOOD, etc.

    @JsonProperty("cause")
    private String cause; // ELECTRICAL, GAS_LEAK, CARBON_MONOXIDE, etc.

    @JsonProperty("contributingFactors")
    private List<String> contributingFactors;

    @JsonProperty("impact")
    private String impact; // MINOR, MODERATE, SEVERE, CATASTROPHIC

    @JsonProperty("affectedPeople")
    private Integer affectedPeople;

    @JsonProperty("injuredPeople")
    private Integer injuredPeople;

    @JsonProperty("missingPeople")
    private Integer missingPeople;

    @JsonProperty("evacuatedPeople")
    private Integer evacuatedPeople;

    @JsonProperty("propertyDamage")
    private String propertyDamage; // NONE, MINOR, MAJOR, TOTAL_LOSS

    @JsonProperty("environmentalImpact")
    private String environmentalImpact; // NONE, MINOR, MODERATE, SEVERE

    @JsonProperty("timeline")
    private List<TimelineEvent> timeline;

    @JsonProperty("witnesses")
    private List<Witness> witnesses;

    @JsonProperty("evidence")
    private List<Evidence> evidence;

    @JsonProperty("authoritiesNotified")
    private Boolean authoritiesNotified = false;

    @JsonProperty("authorityTypes")
    private List<String> authorityTypes; // POLICE, FIRE, MEDICAL, EMERGENCY_SERVICES

    @JsonProperty("emergencyServicesCalled")
    private Boolean emergencyServicesCalled = false;

    @JsonProperty("mutualAid")
    private Boolean mutualAid = false;

    @JsonProperty("areaIsolated")
    private Boolean areaIsolated = false;

    @JsonProperty("utilitiesAffected")
    private List<String> utilitiesAffected; // ELECTRICITY, GAS, WATER, INTERNET, etc.

    @JsonProperty("trafficAffected")
    private Boolean trafficAffected = false;

    @JsonProperty("businessImpact")
    private String businessImpact; // NONE, MINOR, MODERATE, MAJOR

    @JsonProperty("followUpActions")
    private List<FollowUpAction> followUpActions;

    @JsonProperty("investigationRequired")
    private Boolean investigationRequired = false;

    @JsonProperty("insuranceClaim")
    private Boolean insuranceClaim = false;

    @JsonProperty("legalImplications")
    private Boolean legalImplications = false;

    @JsonProperty("preventionMeasures")
    private List<String> preventionMeasures;

    @JsonProperty("lessonsLearned")
    private String lessonsLearned;

    @JsonProperty("recommendations")
    private String recommendations;

    // Default constructor
    public IncidentDetails() {
        this.authoritiesNotified = false;
        this.emergencyServicesCalled = false;
        this.mutualAid = false;
        this.areaIsolated = false;
        this.trafficAffected = false;
        this.investigationRequired = false;
        this.insuranceClaim = false;
        this.legalImplications = false;
    }

    // Getters and Setters
    public String getIncidentType() {
        return incidentType;
    }

    public void setIncidentType(String incidentType) {
        this.incidentType = incidentType;
    }

    public String getCause() {
        return cause;
    }

    public void setCause(String cause) {
        this.cause = cause;
    }

    public List<String> getContributingFactors() {
        return contributingFactors;
    }

    public void setContributingFactors(List<String> contributingFactors) {
        this.contributingFactors = contributingFactors;
    }

    public String getImpact() {
        return impact;
    }

    public void setImpact(String impact) {
        this.impact = impact;
    }

    public Integer getAffectedPeople() {
        return affectedPeople;
    }

    public void setAffectedPeople(Integer affectedPeople) {
        this.affectedPeople = affectedPeople;
    }

    public Integer getInjuredPeople() {
        return injuredPeople;
    }

    public void setInjuredPeople(Integer injuredPeople) {
        this.injuredPeople = injuredPeople;
    }

    public Integer getMissingPeople() {
        return missingPeople;
    }

    public void setMissingPeople(Integer missingPeople) {
        this.missingPeople = missingPeople;
    }

    public Integer getEvacuatedPeople() {
        return evacuatedPeople;
    }

    public void setEvacuatedPeople(Integer evacuatedPeople) {
        this.evacuatedPeople = evacuatedPeople;
    }

    public String getPropertyDamage() {
        return propertyDamage;
    }

    public void voidPropertyDamage(String propertyDamage) {
        this.propertyDamage = propertyDamage;
    }

    public void setPropertyDamage(String propertyDamage) {
        this.propertyDamage = propertyDamage;
    }

    public String getEnvironmentalImpact() {
        return environmentalImpact;
    }

    public void setEnvironmentalImpact(String environmentalImpact) {
        this.environmentalImpact = environmentalImpact;
    }

    public List<TimelineEvent> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<TimelineEvent> timeline) {
        this.timeline = timeline;
    }

    public List<Witness> getWitnesses() {
        return witnesses;
    }

    public void setWitnesses(List<Witness> witnesses) {
        this.witnesses = witnesses;
    }

    public List<Evidence> getEvidence() {
        return evidence;
    }

    public void setEvidence(List<Evidence> evidence) {
        this.evidence = evidence;
    }

    public Boolean getAuthoritiesNotified() {
        return authoritiesNotified;
    }

    public void setAuthoritiesNotified(Boolean authoritiesNotified) {
        this.authoritiesNotified = authoritiesNotified;
    }

    public List<String> getAuthorityTypes() {
        return authorityTypes;
    }

    public void setAuthorityTypes(List<String> authorityTypes) {
        this.authorityTypes = authorityTypes;
    }

    public Boolean getEmergencyServicesCalled() {
        return emergencyServicesCalled;
    }

    public void setEmergencyServicesCalled(Boolean emergencyServicesCalled) {
        this.emergencyServicesCalled = emergencyServicesCalled;
    }

    public Boolean getMutualAid() {
        return mutualAid;
    }

    public void setMutualAid(Boolean mutualAid) {
        this.mutualAid = mutualAid;
    }

    public Boolean getAreaIsolated() {
        return areaIsolated;
    }

    public void setAreaIsolated(Boolean areaIsolated) {
        this.areaIsolated = areaIsolated;
    }

    public List<String> getUtilitiesAffected() {
        return utilitiesAffected;
    }

    public void setUtilitiesAffected(List<String> utilitiesAffected) {
        this.utilitiesAffected = utilitiesAffected;
    }

    public Boolean getTrafficAffected() {
        return trafficAffected;
    }

    public void setTrafficAffected(Boolean trafficAffected) {
        this.trafficAffected = trafficAffected;
    }

    public String getBusinessImpact() {
        return businessImpact;
    }

    public void setBusinessImpact(String businessImpact) {
        this.businessImpact = businessImpact;
    }

    public List<FollowUpAction> getFollowUpActions() {
        return followUpActions;
    }

    public void setFollowUpActions(List<FollowUpAction> followUpActions) {
        this.followUpActions = followUpActions;
    }

    public Boolean getInvestigationRequired() {
        return investigationRequired;
    }

    public void setInvestigationRequired(Boolean investigationRequired) {
        this.investigationRequired = investigationRequired;
    }

    public Boolean getInsuranceClaim() {
        return insuranceClaim;
    }

    public void setInsuranceClaim(Boolean insuranceClaim) {
        this.insuranceClaim = insuranceClaim;
    }

    public Boolean getLegalImplications() {
        return legalImplications;
    }

    public void setLegalImplications(Boolean legalImplications) {
        this.legalImplications = legalImplications;
    }

    public List<String> getPreventionMeasures() {
        return preventionMeasures;
    }

    public void setPreventionMeasures(List<String> preventionMeasures) {
        this.preventionMeasures = preventionMeasures;
    }

    public String getLessonsLearned() {
        return lessonsLearned;
    }

    public void setLessonsLearned(String lessonsLearned) {
        this.lessonsLearned = lessonsLearned;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
    }

    // Utility methods
    public boolean hasPeopleAffected() {
        return affectedPeople != null && affectedPeople > 0;
    }

    public boolean hasPeopleInjured() {
        return injuredPeople != null && injuredPeople > 0;
    }

    public boolean hasPeopleMissing() {
        return missingPeople != null && missingPeople > 0;
    }

    public boolean hasEvacuation() {
        return evacuatedPeople != null && evacuatedPeople > 0;
    }

    public boolean hasPropertyDamage() {
        return propertyDamage != null && !"NONE".equals(propertyDamage);
    }

    public boolean hasEnvironmentalImpact() {
        return environmentalImpact != null && !"NONE".equals(environmentalImpact);
    }

    public boolean requiresFollowUp() {
        return followUpActions != null && !followUpActions.isEmpty();
    }

    public int getTotalPeopleAffected() {
        int total = 0;
        if (affectedPeople != null) total += affectedPeople;
        if (injuredPeople != null) total += injuredPeople;
        if (missingPeople != null) total += missingPeople;
        if (evacuatedPeople != null) total += evacuatedPeople;
        return total;
    }

    @Override
    public String toString() {
        return "IncidentDetails{" +
                "incidentType='" + incidentType + '\'' +
                ", cause='" + cause + '\'' +
                ", impact='" + impact + '\'' +
                ", affectedPeople=" + affectedPeople +
                ", injuredPeople=" + injuredPeople +
                ", propertyDamage='" + propertyDamage + '\'' +
                ", authoritiesNotified=" + authoritiesNotified +
                ", totalPeopleAffected=" + getTotalPeopleAffected() +
                '}';
    }

    /**
     * Timeline event for incident progression.
     */
    public static class TimelineEvent {
        @JsonProperty("timestamp")
        private String timestamp;

        @JsonProperty("event")
        private String event;

        @JsonProperty("description")
        private String description;

        @JsonProperty("actor")
        private String actor; // Person or system that performed the action

        @JsonProperty("location")
        private String location;

        @JsonProperty("outcome")
        private String outcome;

        public TimelineEvent() {
        }

        public TimelineEvent(String event, String description) {
            this.event = event;
            this.description = description;
        }

        // Getters and Setters
        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public String getEvent() {
            return event;
        }

        public void setEvent(String event) {
            this.event = event;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getActor() {
            return actor;
        }

        public void setActor(String actor) {
            this.actor = actor;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String getOutcome() {
            return outcome;
        }

        public void setOutcome(String outcome) {
            this.outcome = outcome;
        }

        @Override
        public String toString() {
            return "TimelineEvent{" +
                    "event='" + event + '\'' +
                    ", description='" + description + '\'' +
                    ", actor='" + actor + '\'' +
                    ", timestamp='" + timestamp + '\'' +
                    '}';
        }
    }

    /**
     * Witness information.
     */
    public static class Witness {
        @JsonProperty("name")
        private String name;

        @JsonProperty("contactInfo")
        private String contactInfo;

        @JsonProperty("statement")
        private String statement;

        @JsonProperty("witnessedTime")
        private String witnessedTime;

        @JsonProperty("location")
        private String location;

        @JsonProperty("isCredible")
        private Boolean isCredible = true;

        @JsonProperty("notes")
        private String notes;

        public Witness() {
            this.isCredible = true;
        }

        public Witness(String name, String statement) {
            this();
            this.name = name;
            this.statement = statement;
        }

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getContactInfo() {
            return contactInfo;
        }

        public void setContactInfo(String contactInfo) {
            this.contactInfo = contactInfo;
        }

        public String getStatement() {
            return statement;
        }

        public void setStatement(String statement) {
            this.statement = statement;
        }

        public String getWitnessedTime() {
            return witnessedTime;
        }

        public void setWitnessedTime(String witnessedTime) {
            this.witnessedTime = witnessedTime;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public Boolean getIsCredible() {
            return isCredible;
        }

        public void setIsCredible(Boolean isCredible) {
            this.isCredible = isCredible;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        @Override
        public String toString() {
            return "Witness{" +
                    "name='" + name + '\'' +
                    ", isCredible=" + isCredible +
                    ", witnessedTime='" + witnessedTime + '\'' +
                    '}';
        }
    }

    /**
     * Evidence information.
     */
    public static class Evidence {
        @JsonProperty("type")
        private String type; // PHOTO, VIDEO, AUDIO, DOCUMENT, PHYSICAL

        @JsonProperty("description")
        private String description;

        @JsonProperty("location")
        private String location;

        @JsonProperty("url")
        private String url;

        @JsonProperty("collectedBy")
        private String collectedBy;

        @JsonProperty("collectedTime")
        private String collectedTime;

        @JsonProperty("chainOfCustody")
        private String chainOfCustody;

        @JsonProperty("isOriginal")
        private Boolean isOriginal = true;

        public Evidence() {
            this.isOriginal = true;
        }

        public Evidence(String type, String description) {
            this();
            this.type = type;
            this.description = description;
        }

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getCollectedBy() {
            return collectedBy;
        }

        public void setCollectedBy(String collectedBy) {
            this.collectedBy = collectedBy;
        }

        public String getCollectedTime() {
            return collectedTime;
        }

        public void setCollectedTime(String collectedTime) {
            this.collectedTime = collectedTime;
        }

        public String getChainOfCustody() {
            return chainOfCustody;
        }

        public void setChainOfCustody(String chainOfCustody) {
            this.chainOfCustody = chainOfCustody;
        }

        public Boolean getIsOriginal() {
            return isOriginal;
        }

        public void setIsOriginal(Boolean isOriginal) {
            this.isOriginal = isOriginal;
        }

        @Override
        public String toString() {
            return "Evidence{" +
                    "type='" + type + '\'' +
                    ", description='" + description + '\'' +
                    ", isOriginal=" + isOriginal +
                    ", collectedBy='" + collectedBy + '\'' +
                    '}';
        }
    }

    /**
     * Follow-up action items.
     */
    public static class FollowUpAction {
        @JsonProperty("action")
        private String action;

        @JsonProperty("assignedTo")
        private String assignedTo;

        @JsonProperty("dueDate")
        private String dueDate;

        @JsonProperty("status")
        private String status; // PENDING, IN_PROGRESS, COMPLETED, CANCELLED

        @JsonProperty("priority")
        private String priority; // LOW, MEDIUM, HIGH, URGENT

        @JsonProperty("description")
        private String description;

        @JsonProperty("notes")
        private String notes;

        public FollowUpAction() {
        }

        public FollowUpAction(String action, String assignedTo, String dueDate) {
            this.action = action;
            this.assignedTo = assignedTo;
            this.dueDate = dueDate;
        }

        // Getters and Setters
        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getAssignedTo() {
            return assignedTo;
        }

        public void setAssignedTo(String assignedTo) {
            this.assignedTo = assignedTo;
        }

        public String getDueDate() {
            return dueDate;
        }

        public void setDueDate(String dueDate) {
            this.dueDate = dueDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        @Override
        public String toString() {
            return "FollowUpAction{" +
                    "action='" + action + '\'' +
                    ", assignedTo='" + assignedTo + '\'' +
                    ", status='" + status + '\'' +
                    ", priority='" + priority + '\'' +
                    ", dueDate='" + dueDate + '\'' +
                    '}';
        }
    }
}