package com.canbey.bankatm.model;

import com.canbey.bankatm.exception.AccountLockedException;
import com.canbey.bankatm.exception.ValidationException;
import com.canbey.bankatm.model.enums.Role;

public class Customer {

    private static final int MAX_FAILED_LOGIN_ATTEMPTS = 3;

    private final String customerNumber;
    private final String firstName;
    private final String lastName;
    private String pinHash;
    private Role role;
    private int failedLoginAttempts;
    private boolean active;
    private boolean locked;

    public Customer(String customerNumber,
                    String firstName,
                    String lastName,
                    String pinHash,
                    Role role,
                    int failedLoginAttempts,
                    boolean active,
                    boolean locked) {
        this.customerNumber = requireText(customerNumber, "Customer number");
        this.firstName = requireText(firstName, "First name");
        this.lastName = requireText(lastName, "Last name");
        this.pinHash = requireText(pinHash, "PIN hash");
        this.role = role;
        this.failedLoginAttempts = failedLoginAttempts;
        this.active = active;
        this.locked = locked;
    }

    public String getCustomerNumber() {
        return customerNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPinHash() {
        return pinHash;
    }

    public Role getRole() {
        return role;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public void verifyCanLogin() {
        if (!active) {
            throw new AccountLockedException("Customer is inactive.");
        }
        if (locked) {
            throw new AccountLockedException("Customer is locked.");
        }
    }

    public void registerFailedLoginAttempt() {
        failedLoginAttempts++;
        if (failedLoginAttempts >= MAX_FAILED_LOGIN_ATTEMPTS) {
            locked = true;
        }
    }

    public void resetFailedLoginAttempts() {
        failedLoginAttempts = 0;
    }

    public void unlock() {
        locked = false;
        failedLoginAttempts = 0;
    }

    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    public void changePinHash(String newPinHash) {
        this.pinHash = requireText(newPinHash, "New PIN hash");
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }
}