package com.example.mymechanics.customer.repository;
import com.example.mymechanics.customer.entity.CustomerProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;
public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, UUID> {
    Optional<CustomerProfile> findByKeycloakUserId(String subject);
    @Modifying
    @Query(value="""
        insert into customer_profiles (id, keycloak_user_id, created_at, updated_at)
        values (:id, :subject, current_timestamp, current_timestamp)
        on conflict (keycloak_user_id) do nothing
        """, nativeQuery=true)
    int initialize(@Param("id") UUID id, @Param("subject") String subject);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from CustomerProfile p where p.keycloakUserId = :subject")
    Optional<CustomerProfile> findForUpdate(@Param("subject") String subject);
}
