package com.prms.service;

import java.util.List;

import com.prms.entity.AdminNotification;

public interface IAdminNotificationService {

    AdminNotification createNotification(
            String title,
            String message,
            String type,
            Long referenceId,
            String actionUrl);

    List<AdminNotification> getAllNotifications();

    List<AdminNotification> getRecentNotifications();

    List<AdminNotification> getUnreadNotifications();

    long getUnreadCount();

    void markAsRead(Long notificationId);

    void markAllAsRead();

    void deleteNotification(Long notificationId);
    
    AdminNotification getNotificationById(Long notificationId);
    
    List<AdminNotification> getFilteredNotifications(String filter);
}