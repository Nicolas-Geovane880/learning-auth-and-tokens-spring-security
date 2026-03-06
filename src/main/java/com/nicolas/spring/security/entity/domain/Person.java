package com.nicolas.spring.security.entity.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter
@EqualsAndHashCode (of = "id") @Builder @NoArgsConstructor
@AllArgsConstructor @Table (name = "person")
public class Person {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "name", nullable = false)
    private String name;

    @Column (name = "last_name")
    private String lastName;

    @Column (name = "age")
    private int age;
}
