package com.example.mobile_banking_api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name="medias")
public class Media {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false,length = 10)
    private String extension;

    @Column(unique=true, nullable=false, length=185)
    private String name ;

    @Column(nullable=false, length=100)
    private String mimeTypeFile;

    @Column(nullable=false)
    private Boolean isDeleted;

}
