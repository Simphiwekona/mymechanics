package com.example.mymechanics.catalogue.repository;

import com.example.mymechanics.catalogue.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, UUID> {
    @Query("""
        select s from ServiceItem s join fetch s.category c
        where s.active = true and c.active = true
        order by c.displayOrder, c.code, s.displayOrder, s.code
        """)
    List<ServiceItem> findAvailable();

    @Query("""
        select s from ServiceItem s join fetch s.category c
        where s.active = true and c.active = true and c.code = :code
        order by s.displayOrder, s.code
        """)
    List<ServiceItem> findAvailableByCategory(@Param("code") String code);

    @Query("""
        select s from ServiceItem s join fetch s.category c
        where s.active = true and c.active = true and s.code = :code
        """)
    Optional<ServiceItem> findAvailableByCode(@Param("code") String code);

    // Reuse during booking creation: recheck availability on the server.
    @Query("""
        select s from ServiceItem s join fetch s.category c
        where s.active = true and c.active = true and s.id = :id
        """)
    Optional<ServiceItem> findAvailableById(@Param("id") UUID id);
}
