package com.example.mymechanics.catalogue.repository;

import com.example.mymechanics.catalogue.entity.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, UUID> {
    List<ServiceCategory> findAllByActiveTrueOrderByDisplayOrderAscCodeAsc();
    Optional<ServiceCategory> findByCodeAndActiveTrue(String code);
}
