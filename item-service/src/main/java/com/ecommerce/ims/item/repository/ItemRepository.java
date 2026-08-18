package com.ecommerce.ims.item.repository;

import com.ecommerce.ims.item.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * High-level data interface wrapping complete database CRUD transaction executions.
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
}