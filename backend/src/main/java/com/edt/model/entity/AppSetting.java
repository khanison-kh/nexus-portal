package com.edt.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "edt_app_settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AppSetting {

    @Id
    @Column(nullable = false, unique = true, length = 100)
    private String key;

    @Column(nullable = false, length = 500)
    private String value;

    @Column(length = 200)
    private String description;
}
