package com.fooddonation.service;

import com.fooddonation.dao.UserDao;
import com.fooddonation.model.RegistrationRequest;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.util.AppException;
import com.fooddonation.util.PasswordHasher;
import com.fooddonation.util.ValidationUtil;

import java.util.Optional;
import java.util.UUID;

public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User login(String email, char[] password) throws AppException {
        String cleanEmail = ValidationUtil.required(email, "Email").toLowerCase();
        Optional<User> found = userDao.findByEmail(cleanEmail);
        if (found.isEmpty() || !PasswordHasher.verify(password, found.get().getPasswordHash())) {
            throw new AppException("Invalid email or password.");
        }
        User user = found.get();
        if (!user.isActive()) {
            throw new AppException("This account is suspended. Contact the administrator.");
        }
        if (!user.isApproved()) {
            throw new AppException("Your registration is pending admin approval.");
        }
        return user;
    }

    public void register(RegistrationRequest request) throws AppException {
        validateRegistration(request);
        User user = new User();
        user.setOrganizationName(ValidationUtil.required(request.getOrganizationName(), "Organization name"));
        user.setContactPerson(ValidationUtil.required(request.getContactPerson(), "Contact person"));
        user.setEmail(ValidationUtil.required(request.getEmail(), "Email").toLowerCase());
        user.setPhone(ValidationUtil.required(request.getPhone(), "Phone"));
        user.setAddress(ValidationUtil.required(request.getAddress(), "Address"));
        user.setRole(request.getRole());
        user.setPasswordHash(PasswordHasher.hash(request.getPassword().toCharArray()));
        user.setApproved(request.getRole() == Role.ADMIN);
        user.setActive(true);
        userDao.createUser(user, request);
    }

    public String resetPassword(String email) throws AppException {
        String temporaryPassword = "FDR-" + UUID.randomUUID().toString().substring(0, 8);
        String hash = PasswordHasher.hash(temporaryPassword.toCharArray());
        userDao.updatePassword(ValidationUtil.required(email, "Email").toLowerCase(), hash);
        return temporaryPassword;
    }

    private void validateRegistration(RegistrationRequest request) throws AppException {
        if (request.getRole() == null) {
            throw new AppException("Select a role.");
        }
        ValidationUtil.required(request.getOrganizationName(), "Organization name");
        ValidationUtil.required(request.getContactPerson(), "Contact person");
        ValidationUtil.validateEmail(request.getEmail());
        ValidationUtil.validatePhone(request.getPhone());
        ValidationUtil.required(request.getAddress(), "Address");
        ValidationUtil.validatePassword(request.getPassword(), request.getConfirmPassword());
        if (request.getRole() == Role.DONOR) {
            ValidationUtil.required(request.getOrganizationType(), "Donor type");
            ValidationUtil.required(request.getLicenseOrRegistrationNumber(), "License number");
        }
        if (request.getRole() == Role.NGO) {
            ValidationUtil.required(request.getLicenseOrRegistrationNumber(), "Registration number");
            ValidationUtil.required(request.getServiceArea(), "Service area");
            if (request.getCapacityPerDay() <= 0) {
                throw new AppException("Daily capacity must be greater than zero.");
            }
        }
    }
}
