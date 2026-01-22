package com.edt.model.entity.location;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "edt_rooms")
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    @jakarta.persistence.Column(name = "ade_resource_id")
    private Integer adeResourceId;

    private int capacity;

    @Enumerated(EnumType.STRING)
    private RoomType type;

    public enum RoomType {
        STANDARD, COMPUTER, AMPHI, OTHER
    }
}
