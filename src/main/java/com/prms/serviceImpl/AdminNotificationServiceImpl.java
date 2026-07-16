package com.prms.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prms.entity.AdminNotification;
import com.prms.repository.AdminNotificationRepository;
import com.prms.service.IAdminNotificationService;

@Service
@Transactional
public class AdminNotificationServiceImpl
        implements IAdminNotificationService {

    @Autowired
    private AdminNotificationRepository adminNotificationRepository;

    @Override
    public AdminNotification createNotification(
            String title,
            String message,
            String type,
            Long referenceId,
            String actionUrl) {

        AdminNotification notification = new AdminNotification();

        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceId(referenceId);
        notification.setActionUrl(actionUrl);
        notification.setRead(false);

        return adminNotificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminNotification> getAllNotifications() {
        return adminNotificationRepository
                .findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminNotification> getRecentNotifications() {
        return adminNotificationRepository
                .findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminNotification> getUnreadNotifications() {
        return adminNotificationRepository
                .findByReadFalseOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return adminNotificationRepository.countByReadFalse();
    }

    @Override
    public void markAsRead(Long notificationId) {

        AdminNotification notification =
                adminNotificationRepository.findById(notificationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Admin notification not found: "
                                                + notificationId));

        notification.setRead(true);
        adminNotificationRepository.save(notification);
    }

    @Override
    public void markAllAsRead() {

        List<AdminNotification> unreadNotifications =
                adminNotificationRepository
                        .findByReadFalseOrderByCreatedAtDesc();

        unreadNotifications.forEach(
                notification -> notification.setRead(true));

        adminNotificationRepository.saveAll(unreadNotifications);
    }

    @Override
    public void deleteNotification(Long notificationId) {

        if (!adminNotificationRepository.existsById(notificationId)) {
            throw new IllegalArgumentException(
                    "Admin notification not found: " + notificationId);
        }

        adminNotificationRepository.deleteById(notificationId);
    }
    
    
    
    @Override
    @Transactional(readOnly = true)
    public AdminNotification getNotificationById(Long notificationId) {

        return adminNotificationRepository.findById(notificationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Admin notification not found: "
                                        + notificationId));
    }
    
    
    @Override
    @Transactional(readOnly = true)
    public List<AdminNotification> getFilteredNotifications(String filter) {

        if (filter == null || filter.isBlank()
                || "ALL".equalsIgnoreCase(filter)) {

            return adminNotificationRepository
                    .findAllByOrderByCreatedAtDesc();
        }

        if ("UNREAD".equalsIgnoreCase(filter)) {

            return adminNotificationRepository
                    .findByReadFalseOrderByCreatedAtDesc();
        }

        if ("READ".equalsIgnoreCase(filter)) {

            return adminNotificationRepository
                    .findByReadTrueOrderByCreatedAtDesc();
        }

        return adminNotificationRepository
                .findByTypeIgnoreCaseOrderByCreatedAtDesc(filter);
    }
}