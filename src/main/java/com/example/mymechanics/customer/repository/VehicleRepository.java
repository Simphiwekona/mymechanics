package com.example.mymechanics.customer.repository;
import com.example.mymechanics.customer.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    List<Vehicle> findAllByCustomerId(UUID customerId);
    boolean existsByCustomerId(UUID customerId);
    boolean existsByCustomerIdAndRegistrationNumber(UUID customerId, String registrationNumber);
}
