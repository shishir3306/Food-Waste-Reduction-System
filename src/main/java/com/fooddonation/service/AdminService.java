package com.fooddonation.service;

import com.fooddonation.dao.DonationDao;
import com.fooddonation.dao.PickupDao;
import com.fooddonation.dao.UserDao;
import com.fooddonation.model.FoodDonation;
import com.fooddonation.model.PickupRequest;
import com.fooddonation.model.User;
import com.fooddonation.util.AppException;

import java.util.List;

public class AdminService {
    private final UserDao userDao;
    private final DonationDao donationDao;
    private final PickupDao pickupDao;

    public AdminService(UserDao userDao, DonationDao donationDao, PickupDao pickupDao) {
        this.userDao = userDao;
        this.donationDao = donationDao;
        this.pickupDao = pickupDao;
    }

    public List<User> users() throws AppException {
        return userDao.findAll();
    }

    public List<FoodDonation> donations() throws AppException {
        return donationDao.findAll();
    }

    public List<PickupRequest> pickups() throws AppException {
        return pickupDao.findAll();
    }

    public void approveUser(int userId) throws AppException {
        userDao.updateApproval(userId, true);
        userDao.updateActive(userId, true);
    }

    public void rejectUser(int userId) throws AppException {
        userDao.updateApproval(userId, false);
        userDao.updateActive(userId, false);
    }

    public void suspendUser(int userId) throws AppException {
        userDao.updateActive(userId, false);
    }

    public void activateUser(int userId) throws AppException {
        userDao.updateActive(userId, true);
    }
}
