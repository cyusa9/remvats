package rw.ac.auca.realestate.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", unique = true, nullable = false, length = 80)
    private String username;

    // ALWAYS store BCrypt hash — never plaintext
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Allowed values: ADMIN, AGENT
    @Column(name = "role", nullable = false, length = 20)
    private String role;

    @Column(name = "otp_code", length = 6)
    private String otpCode;

    @Column(name = "otp_expires_at")
    private LocalDateTime otpExpiresAt;

    @Column(name = "verified", nullable = false)
    private Boolean verified = false;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    // ONE user → ONE agent (owning side)
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", unique = true)
    private Agent agent;   // null for ADMIN role

    // --- Constructors ---
    public User() {}

    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }
    public LocalDateTime getOtpExpiresAt() { return otpExpiresAt; }
    public void setOtpExpiresAt(LocalDateTime otpExpiresAt) { this.otpExpiresAt = otpExpiresAt; }
    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }

    @Override
    public String toString() { return username + " [" + role + "]"; }
}
