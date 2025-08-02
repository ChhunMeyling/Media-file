package com.example.mobile_banking_api.repository;

import com.example.mobile_banking_api.domain.Media;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MediaRepository extends JpaRepository<Media, Integer> {
    Optional<Media> findByNameAndExtension(String name, String extension);

}
