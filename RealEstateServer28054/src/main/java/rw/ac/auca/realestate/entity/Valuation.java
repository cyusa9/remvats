package rw.ac.auca.realestate.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "valuations")
public class Valuation implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MANY valuations → ONE property
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    // MANY valuations → ONE agent
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "estimated_price", nullable = false)
    private Double estimatedPrice;

    @Column(name = "currency", length = 10)
    private String currency = "RWF";

    // Allowed values: COMPARATIVE, INCOME, COST, AUTOMATED
    @Column(name = "method", length = 30)
    private String method;

    @Column(name = "valuation_date", nullable = false)
    private LocalDate valuationDate;

    // Allowed values: HOT, NORMAL, SLOW
    @Column(name = "market_condition", length = 20)
    private String marketCondition;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // --- Constructors ---
    public Valuation() {}

    public Valuation(Property property, Agent agent, Double estimatedPrice,
                     String method, LocalDate valuationDate) {
        this.property = property;
        this.agent = agent;
        this.estimatedPrice = estimatedPrice;
        this.method = method;
        this.valuationDate = valuationDate;
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }
    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public Double getEstimatedPrice() { return estimatedPrice; }
    public void setEstimatedPrice(Double estimatedPrice) { this.estimatedPrice = estimatedPrice; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public LocalDate getValuationDate() { return valuationDate; }
    public void setValuationDate(LocalDate valuationDate) { this.valuationDate = valuationDate; }
    public String getMarketCondition() { return marketCondition; }
    public void setMarketCondition(String marketCondition) { this.marketCondition = marketCondition; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
