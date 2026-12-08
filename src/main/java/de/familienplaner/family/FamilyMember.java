package de.familienplaner.family;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** A parent or child of the family. Sign-in data of parents lives in {@code ParentAccount}. */
@Entity
@Table(name = "family_member")
public class FamilyMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Detects concurrent changes (NFA-41). */
    @Version
    private long version;

    @Column(name = "display_name", nullable = false, length = 40)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberColor color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MemberSymbol symbol;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected FamilyMember() {
        // for JPA
    }

    public FamilyMember(String displayName, MemberRole role, MemberColor color, MemberSymbol symbol, Instant createdAt) {
        this.displayName = displayName;
        this.role = role;
        this.color = color;
        this.symbol = symbol;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public long getVersion() {
        return version;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }

    public MemberColor getColor() {
        return color;
    }

    public void setColor(MemberColor color) {
        this.color = color;
    }

    public MemberSymbol getSymbol() {
        return symbol;
    }

    public void setSymbol(MemberSymbol symbol) {
        this.symbol = symbol;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isParent() {
        return role == MemberRole.PARENT;
    }
}
