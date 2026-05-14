package rw.ac.auca.realestate.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "agents")
public class Agent implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", unique = true, nullable = false, length = 150)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    // Pattern enforced at service layer: RW-YYYY-XXXXX
    @Column(name = "license_number", unique = true, length = 30)
    private String licenseNumber;

    @Column(name = "agency_name", length = 150)
    private String agencyName = "Rwanda Realty Hub";

    // Allowed values: RESIDENTIAL, COMMERCIAL, LAND
    @Column(name = "specialisation", length = 30)
    private String specialisation;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    // ONE agent → MANY valuations
    @OneToMany(mappedBy = "agent", fetch = FetchType.LAZY)
    private List<Valuation> valuations = new ArrayList<>();

    // MANY agents ↔ MANY properties (this is the OWNING side)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "property_agent",
        joinColumns = @JoinColumn(name = "agent_id"),
        inverseJoinColumns = @JoinColumn(name = "property_id")
    )
    private Set<Property> properties = new HashSet<>();

    // ONE agent ← ONE user (inverse side)
    @OneToOne(mappedBy = "agent", fetch = FetchType.LAZY)
    private User user;

    // --- Constructors ---
    public Agent() {}

    public Agent(String fullName, String email, String licenseNumber, LocalDate hireDate) {
        this.fullName = fullName;
        this.email = email;
        this.licenseNumber = licenseNumber;
        this.hireDate = hireDate;
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getAgencyName() { return agencyName; }
    public void setAgencyName(String agencyName) { this.agencyName = agencyName; }
    public String getSpecialisation() { return specialisation; }
    public void setSpecialisation(String specialisation) { this.specialisation = specialisation; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public List<Valuation> getValuations() { return valuations; }
    public void setValuations(List<Valuation> valuations) { this.valuations = valuations; }
    public Set<Property> getProperties() { return properties; }
    public void setProperties(Set<Property> properties) { this.properties = properties; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    @Override
    public String toString() { return fullName + " (" + licenseNumber + ")"; }
}
