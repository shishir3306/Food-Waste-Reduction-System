package com.fooddonation.model;

import java.time.LocalDateTime;

public class FoodDonation {
    private int id;
    private int donorId;
    private String donorName;
    private String acceptedNgoName;
    private Integer acceptedByNgoId;
    private String foodName;
    private String quantity;
    private String foodType;
    private LocalDateTime preparationDate;
    private LocalDateTime expiryDate;
    private String pickupAddress;
    private String handlingInstructions;
    private String imagePath;
    private DonationStatus status;
    private LocalDateTime createdAt;

    public FoodDonation() {
        this.status = DonationStatus.AVAILABLE;
        this.createdAt = LocalDateTime.now();
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDateTime.now());
    }

    public boolean expiresWithinHours(long hours) {
        if (expiryDate == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        return expiryDate.isAfter(now) && expiryDate.isBefore(now.plusHours(hours));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDonorId() {
        return donorId;
    }

    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getAcceptedNgoName() {
        return acceptedNgoName;
    }

    public void setAcceptedNgoName(String acceptedNgoName) {
        this.acceptedNgoName = acceptedNgoName;
    }

    public Integer getAcceptedByNgoId() {
        return acceptedByNgoId;
    }

    public void setAcceptedByNgoId(Integer acceptedByNgoId) {
        this.acceptedByNgoId = acceptedByNgoId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) {
        this.foodType = foodType;
    }

    public LocalDateTime getPreparationDate() {
        return preparationDate;
    }

    public void setPreparationDate(LocalDateTime preparationDate) {
        this.preparationDate = preparationDate;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getHandlingInstructions() {
        return handlingInstructions;
    }

    public void setHandlingInstructions(String handlingInstructions) {
        this.handlingInstructions = handlingInstructions;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public DonationStatus getStatus() {
        return status;
    }

    public void setStatus(DonationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
