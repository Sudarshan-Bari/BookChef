
package com.bookchef.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.bookchef.enums.BookingStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Customer who creates the booking
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    // Chef selected by customer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chef_id", nullable = false)
    private ChefProfile chef;

    @Column(nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    // Customer service address
    @Column(nullable = false, length = 500)
    private String serviceAddress;

    private String city;
    private String state;
    private String pincode;
    private String country;

    @Column(nullable = false)
    private Integer guestCount;

    // Store chef's hourly rate when booking is created
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyRateSnapshot;

    // Supports fractional hours
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal durationHours;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    // Temporary payment/booking hold expiry
    private LocalDateTime holdExpiresAt;

    private String cancellationReason;

    // Useful when chef rejects a booking
    @Column(length = 500)
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // One booking can have multiple payment attempts
    @OneToMany(mappedBy = "booking")
    private List<Payment> payments = new ArrayList<>();

    // One booking can have one review
    @OneToOne(mappedBy = "booking")
    private Review review;

    // One booking can have one chef payout
    @OneToOne(mappedBy = "booking")
    private ChefPayout chefPayout;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
