package com.fooddonation.service;

import com.fooddonation.dao.DonationDao;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.FoodDonation;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.util.AppException;
import com.fooddonation.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;

public class DonationService {
    private final DonationDao donationDao;

    public DonationService(DonationDao donationDao) {
        this.donationDao = donationDao;
    }

    public int addDonation(User donor, FoodDonation donation) throws AppException {
        requireRole(donor, Role.DONOR);
        validateDonation(donation);
        donation.setDonorId(donor.getId());
        donation.setStatus(DonationStatus.AVAILABLE);
        return donationDao.create(donation);
    }

    public void updateDonation(User donor, FoodDonation donation) throws AppException {
        requireRole(donor, Role.DONOR);
        validateDonation(donation);
        donation.setDonorId(donor.getId());
        donationDao.update(donation);
    }

    public void cancelDonation(User donor, int donationId) throws AppException {
        requireRole(donor, Role.DONOR);
        donationDao.delete(donationId, donor.getId());
    }

    public List<FoodDonation> myDonations(User donor) throws AppException {
        requireRole(donor, Role.DONOR);
        donationDao.markExpiredDonations();
        return donationDao.findForDonor(donor.getId());
    }

    public List<FoodDonation> availableDonations(String search, String location, String foodType, Double minQuantity)
            throws AppException {
        donationDao.markExpiredDonations();
        return donationDao.findAvailable(search, location, foodType, minQuantity);
    }

    public List<FoodDonation> allDonations(User user) throws AppException {
        if (user.getRole() != Role.ADMIN) {
            throw new AppException("Only administrators can view every donation.");
        }
        donationDao.markExpiredDonations();
        return donationDao.findAll();
    }

    private void validateDonation(FoodDonation donation) throws AppException {
        donation.setFoodName(ValidationUtil.required(donation.getFoodName(), "Food name"));
        ValidationUtil.validateQuantity(donation.getQuantity());
        donation.setFoodType(ValidationUtil.required(donation.getFoodType(), "Food type"));
        donation.setPickupAddress(ValidationUtil.required(donation.getPickupAddress(), "Pickup address"));
        if (donation.getPreparationDate() == null) {
            throw new AppException("Preparation date is required.");
        }
        if (donation.getExpiryDate() == null) {
            throw new AppException("Expiry date is required.");
        }
        if (!donation.getExpiryDate().isAfter(donation.getPreparationDate())) {
            throw new AppException("Expiry must be after preparation date.");
        }
        if (donation.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new AppException("Expired food cannot be listed as available.");
        }
    }

    private void requireRole(User user, Role role) throws AppException {
        if (user == null || user.getRole() != role) {
            throw new AppException("This action is available only for " + role.name().toLowerCase() + " users.");
        }
    }
}
