package com.coworkhub.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "membership_plans")
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private Integer includedHoursPerMonth;

    /** Descuento sobre la hora excedente en (%): 0.20 o 20 equivalen a 20% (RN-07). */
    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal overageDiscount;

    @Column(nullable = false)
    private Integer maxActiveBookings;

    public MembershipPlan() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getIncludedHoursPerMonth() { return includedHoursPerMonth; }
    public void setIncludedHoursPerMonth(Integer includedHoursPerMonth) { this.includedHoursPerMonth = includedHoursPerMonth; }
    public BigDecimal getOverageDiscount() { return overageDiscount; }
    public void setOverageDiscount(BigDecimal overageDiscount) { this.overageDiscount = overageDiscount; }
    public Integer getMaxActiveBookings() { return maxActiveBookings; }
    public void setMaxActiveBookings(Integer maxActiveBookings) { this.maxActiveBookings = maxActiveBookings; }
}
