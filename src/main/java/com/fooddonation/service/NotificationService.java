package com.fooddonation.service;

import com.fooddonation.dao.NotificationDao;
import com.fooddonation.model.Notification;
import com.fooddonation.util.AppException;

import java.util.List;

public class NotificationService {
    private final NotificationDao notificationDao;

    public NotificationService(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    public List<Notification> recent(int userId) throws AppException {
        return notificationDao.findRecentForUser(userId, 8);
    }

    public void create(int userId, String title, String message) throws AppException {
        notificationDao.create(userId, title, message);
    }

    public void markRead(int userId) throws AppException {
        notificationDao.markRead(userId);
    }
}
