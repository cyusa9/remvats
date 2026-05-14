package rw.ac.auca.realestate.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "properties")
public class Property implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "address", nullable = false, length = 300)
    private String address;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "district", length = 100)
    private String district;

    // Allowed values: APARTMENT, HOUSE, COMMERCIAL, PLOT
    @Column(name = "property_type", nullable = false, length = 50)
    private String propertyType;

    @Column(name = "area_m2", nullable = false)
    private Double areaM2;

    @Column(name = "bedrooms")
    private Integer bedrooms;       // nullable for COMMERCIAL/PLOT

    @Column(name = "bathrooms")
    private Integer bathrooms;      // nullable for PLOT

    // Allowed values: AVAILABLE, SOLD, RENTED, DELETED
    @Column(name = "status", nullable = false, length = 20)
    private String status = "AVAILABLE";

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_path", length = 500)
    private String imagePath;  // absolute path to property image file

    @Column(name = "listed_date", nullable = false)
    private LocalDate listedDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private java.time.LocalDateTime createdAt;

    // ONE property → MANY valuations
    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Valuation> valuations = new ArrayList<>();

    // MANY properties ↔ MANY agents (owning side is on Agent)
    @ManyToMany(mappedBy = "properties", fetch = FetchType.LAZY)
    private Set<Agent> agents = new HashSet<>();

    // --- Constructors ---
    public Property() {}

    public Property(String address, String city, String propertyType, Double areaM2, LocalDate listedDate) {
        this.address = address;
        this.city = city;
        this.propertyType = propertyType;
        this.areaM2 = areaM2;
        this.listedDate = listedDate;
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }
    public Double getAreaM2() { return areaM2; }
    public void setAreaM2(Double areaM2) { this.areaM2 = areaM2; }
    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }
    public Integer getBathrooms() { return bathrooms; }
    public void setBathrooms(Integer bathrooms) { this.bathrooms = bathrooms; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public LocalDate getListedDate() { return listedDate; }
    public void setListedDate(LocalDate listedDate) { this.listedDate = listedDate; }
    public List<Valuation> getValuations() { return valuations; }
    public void setValuations(List<Valuation> valuations) { this.valuations = valuations; }
    public Set<Agent> getAgents() { return agents; }
    public void setAgents(Set<Agent> agents) { this.agents = agents; }

    @Override
    public String toString() {
        return address + ", " + city + " [" + propertyType + "]";
    }
}
