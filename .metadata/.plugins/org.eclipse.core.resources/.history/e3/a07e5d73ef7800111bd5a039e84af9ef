package com.ecommerce.ims.inventory.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.ims.inventory.entity.Inventory;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    // Custom query to find inventory by the specific Item ID
    Optional<Inventory> findByItemId(Long itemId);
}