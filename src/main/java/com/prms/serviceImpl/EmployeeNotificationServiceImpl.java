package com.prms.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prms.entity.EmployeeNotification;
import com.prms.repository.EmployeeNotificationRepository;
import com.prms.service.IEmployeeNotificationService;

@Service
@Transactional
public class EmployeeNotificationServiceImpl
        implements IEmployeeNotificationService {

    @Autowired
    private EmployeeNotificationRepository repository;

    @Override
    public EmployeeNotification createNotification(
            Long employeeId,
            String title,
            String message,
            String type,
            String actionUrl) {

        EmployeeNotification notification = new EmployeeNotification();

        notification.setEmployeeId(employeeId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setActionUrl(actionUrl);
        notification.setRead(false);

        return repository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeNotification> getNotifications(Long employeeId) {

        return repository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeNotification> getRecentNotifications(Long employeeId) {

        return repository.findTop5ByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeNotification> getUnreadNotifications(Long employeeId) {

        return repository.findByEmployeeIdAndReadFalseOrderByCreatedAtDesc(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long employeeId) {

        return repository.countByEmployeeIdAndReadFalse(employeeId);
    }

    @Override
    public void markAsRead(Long notificationId) {

        EmployeeNotification notification =
                repository.findById(notificationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Notification not found."));

        notification.setRead(true);

        repository.save(notification);
    }

    @Override
    public void markAllAsRead(Long employeeId) {

        List<EmployeeNotification> notifications =
                repository.findByEmployeeIdAndReadFalseOrderByCreatedAtDesc(employeeId);

        notifications.forEach(n -> n.setRead(true));

        repository.saveAll(notifications);
    }

    @Override
    public void deleteNotification(Long notificationId) {

        repository.deleteById(notificationId);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeNotification getNotification(Long notificationId) {

        return repository.findById(notificationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Notification not found."));
    }
    
    
    @Override
    @Transactional(readOnly = true)
    public List<EmployeeNotification> getFilteredNotifications(
            Long employeeId,
            String filter) {

        if (filter == null ||
            filter.equalsIgnoreCase("ALL")) {

            return repository
                    .findByEmployeeIdOrderByCreatedAtDesc(
                            employeeId);
        }

        if (filter.equalsIgnoreCase("UNREAD")) {

            return repository
                    .findByEmployeeIdAndReadFalseOrderByCreatedAtDesc(
                            employeeId);
        }

        if (filter.equalsIgnoreCase("READ")) {

            return repository
                    .findByEmployeeIdAndReadTrueOrderByCreatedAtDesc(
                            employeeId);
        }

        return repository
                .findByEmployeeIdAndTypeIgnoreCaseOrderByCreatedAtDesc(
                        employeeId,
                        filter);
    }
}