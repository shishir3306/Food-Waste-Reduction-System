package com.fooddonation.model;

public class DashboardStats {
    private int totalUsers;
    private int totalDonations;
    private int activeDonations;
    private double foodRescuedKg;
    private int activeNgos;
    private int completedPickups;
    private int pendingPickups;
    private int expiredDonations;
    private double pickupSuccessRate;

    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(int totalDonations) {
        this.totalDonations = totalDonations;
    }

    public int getActiveDonations() {
        return activeDonations;
    }

    public void setActiveDonations(int activeDonations) {
        this.activeDonations = activeDonations;
    }

    public double getFoodRescuedKg() {
        return foodRescuedKg;
    }

    public void setFoodRescuedKg(double foodRescuedKg) {
        this.foodRescuedKg = foodRescuedKg;
    }

    public int getActiveNgos() {
        return activeNgos;
    }

    public void setActiveNgos(int activeNgos) {
        this.activeNgos = activeNgos;
    }

    public int getCompletedPickups() {
        return completedPickups;
    }

    public void setCompletedPickups(int completedPickups) {
        this.completedPickups = completedPickups;
    }

    public int getPendingPickups() {
        return pendingPickups;
    }

    public void setPendingPickups(int pendingPickups) {
        this.pendingPickups = pendingPickups;
    }

    public int getExpiredDonations() {
        return expiredDonations;
    }

    public void setExpiredDonations(int expiredDonations) {
        this.expiredDonations = expiredDonations;
    }

    public double getPickupSuccessRate() {
        return pickupSuccessRate;
    }

    public void setPickupSuccessRate(double pickupSuccessRate) {
        this.pickupSuccessRate = pickupSuccessRate;
    }
}
