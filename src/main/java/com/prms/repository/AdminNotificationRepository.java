package com.prms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.prms.entity.AdminNotification;

public interface AdminNotificationRepository
        extends JpaRepository<AdminNotification, Long> {

    List<AdminNotification> findAllByOrderByCreatedAtDesc();

    List<AdminNotification> findTop5ByOrderByCreatedAtDesc();

    List<AdminNotification> findByReadFalseOrderByCreatedAtDesc();

    List<AdminNotification> findByReadTrueOrderByCreatedAtDesc();

    List<AdminNotification> findByTypeIgnoreCaseOrderByCreatedAtDesc(
            String type);

    long countByReadFalse();
}