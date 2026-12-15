package com.example.planazum.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.planazum.location.Location;
import com.example.planazum.users.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "event")
@Getter
@Setter
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Tag tag;

    private String imageUrl;

    @Column(nullable = false)
    private int capacity;

    private boolean requiresApproval = false;   // opcional: aceptar/rechazar solicitudes

    @OneToMany(mappedBy = "event")
    private List<Registration> registrations = new ArrayList<>();

    @Embedded
    private Location location;
}