package com.university.courseregistration.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "rooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long roomId;

    @Column(name = "room_number", unique = true, nullable = false, length = 20)
    private String roomNumber;

    @Column(length = 50)
    private String building;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "room_type", length = 50)
    private String roomType;

    @JsonIgnore
    @OneToMany(mappedBy = "room")
    private List<Timetable> timetables;
}

