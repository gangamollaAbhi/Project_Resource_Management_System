package com.prms.service;

import java.util.List;

import com.prms.entity.Notification;

public interface INotificationService {

    Notification createNotification(Long userId,
                                    String title,
                                    String message,
                                    String type);

    List<Notification> getNotifications(Long userId);

    List<Notification> getUnreadNotifications(Long userId);

    long getUnreadCount(Long userId);

    void markAsRead(Long notificationId);

    void markAllAsRead(Long userId);

    void deleteNotification(Long notificationId);

    void deleteAllNotifications(Long userId);
}