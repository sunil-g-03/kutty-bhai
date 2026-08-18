package com.ecommerce.ims.select.repository;

import com.ecommerce.ims.select.entity.SelectionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SelectionRepository extends JpaRepository<SelectionRecord, Long> {
}