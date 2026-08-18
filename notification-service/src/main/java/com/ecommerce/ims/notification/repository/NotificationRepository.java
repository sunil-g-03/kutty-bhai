package com.ecommerce.ims.notification.repository;

import com.ecommerce.ims.notification.entity.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Data Access Object for managing Notification records in the database.
 */
@Repository
public interface NotificationRepository extends JpaRepository<NotificationRecord, Long> {
    // JpaRepository provides standard CRUD operations automatically
}