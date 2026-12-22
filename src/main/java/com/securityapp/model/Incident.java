package com.securityapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Ticket d'incident (table incidents).
 * La règle est gardée sous forme d'identifiant (ruleId) : l'entité DetectionRule
 * appartient au module d'Imane (étape 4) et n'existe pas encore à l'étape 3.
 */
@Entity
@Table(name = "incidents")
public class Incident {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gravite severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Statut status = Statut.OUVERT;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Règle qui a créé l'incident ; null si créé à la main. */
    @Column(name = "rule_id")
    private Long ruleId;

    /** Analyste affecté ; null si personne. Chargé tout de suite pour l'afficher dans les JSP. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

    public Incident() { }

    @PrePersist
    void avantCreation() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = Statut.OUVERT;
    }

    @PreUpdate
    void avantModification() {
        updatedAt = LocalDateTime.now();
    }

    /** Pour les JSP : ${incident.createdAtTexte} affiche "20/11/2026 14:05". */
    public String getCreatedAtTexte() {
        return createdAt == null ? "" : createdAt.format(FORMAT);
    }

    public String getUpdatedAtTexte() {
        return updatedAt == null ? "" : updatedAt.format(FORMAT);
    }

    /** Vrai tant que l'incident n'est ni résolu ni fermé. */
    public boolean isActif() {
        return status == Statut.OUVERT || status == Statut.EN_COURS;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Gravite getSeverity() { return severity; }
    public void setSeverity(Gravite severity) { this.severity = severity; }

    public Statut getStatus() { return status; }
    public void setStatus(Statut status) { this.status = status; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }

    public User getAssignedUser() { return assignedUser; }
    public void setAssignedUser(User assignedUser) { this.assignedUser = assignedUser; }

    @Override
    public String toString() {
        return "Incident{id=" + id + ", " + title + ", " + severity + ", " + status + ", ip=" + ipAddress + "}";
    }
}
