package com.prms.service;
import com.prms.entity.EmployeeNotification;
import java.util.List;

public interface IEmployeeNotificationService {

    EmployeeNotification createNotification(
            Long employeeId,
            String title,
            String message,
            String type,
            String actionUrl);

    List<EmployeeNotification> getNotifications(Long employeeId);

    List<EmployeeNotification> getRecentNotifications(Long employeeId);

    List<EmployeeNotification> getUnreadNotifications(Long employeeId);

    long getUnreadCount(Long employeeId);

    void markAsRead(Long notificationId);

    void markAllAsRead(Long employeeId);

    void deleteNotification(Long notificationId);

    EmployeeNotification getNotification(Long notificationId);
    
    List<EmployeeNotification> getFilteredNotifications(
            Long employeeId,
            String filter);

}