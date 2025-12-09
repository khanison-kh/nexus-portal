package com.edt.model.entity.user;

import com.edt.model.entity.StudentGroup;
import com.edt.model.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "students")
public class Student extends User {

    @Column(unique = true, length = 20)
    private String studentId;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private StudentGroup group;
}
