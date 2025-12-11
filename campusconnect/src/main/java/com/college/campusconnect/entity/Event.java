package com.college.campusconnect.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Lob // Large Object
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    private String organizingClub;

    @Column(nullable = false)
    private LocalDateTime dateTime;

    @Column(nullable = false)
    private String venue;

    private String posterUrl;

    private int maxAttendees;

    private double registrationPrice;

    // Relationship: Many Events belong to One Category
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Relationship: Many Events are attended by Many Users
    @ManyToMany(mappedBy = "registeredEvents", fetch = FetchType.LAZY)
    private Set<User> attendees = new HashSet<>();

}