package com.fooddonation.service;

import com.fooddonation.dao.DonationDao;
import com.fooddonation.dao.NotificationDao;
import com.fooddonation.dao.PickupDao;
import com.fooddonation.dao.ReportDao;
import com.fooddonation.dao.UserDao;

public class AppServices {
    public final AuthService authService;
    public final DonationService donationService;
    public final PickupService pickupService;
    public final ReportService reportService;
    public final AdminService adminService;
    public final NotificationService notificationService;

    public AppServices() {
        UserDao userDao = new UserDao();
        DonationDao donationDao = new DonationDao();
        PickupDao pickupDao = new PickupDao();
        NotificationDao notificationDao = new NotificationDao();
        ReportDao reportDao = new ReportDao();
        this.authService = new AuthService(userDao);
        this.donationService = new DonationService(donationDao);
        this.pickupService = new PickupService(pickupDao);
        this.reportService = new ReportService(reportDao);
        this.adminService = new AdminService(userDao, donationDao, pickupDao);
        this.notificationService = new NotificationService(notificationDao);
    }
}
