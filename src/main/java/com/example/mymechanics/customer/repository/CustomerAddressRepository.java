package com.example.mymechanics.customer.repository;
import com.example.mymechanics.customer.entity.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, UUID> {
    Optional<CustomerAddress> findByCustomerIdAndDefaultAddressTrue(UUID customerId);
}
