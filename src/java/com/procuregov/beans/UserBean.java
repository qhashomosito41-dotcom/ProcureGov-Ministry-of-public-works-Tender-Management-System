package com.procuregov.beans;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * UserBean — JavaBean representing a system user.
 */
public class UserBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int userId;
    private int roleId;
    private String roleName;
    private String fullName;
    private String regNumber;
    private String email;
    private String physicalAddress;
    private String contactNumber;
    private String passwordHash;
    private boolean locked;
    private LocalDateTime createdAt;

    // 🔥 NEW FIELD (IMPORTANT FIX)
    private LocalDateTime lockedUntil;

    public UserBean() {}

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getRoleId() { return roleId; }
    public void setRoleId(int roleId) { this.roleId = roleId; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRegNumber() { return regNumber; }
    public void setRegNumber(String regNumber) { this.regNumber = regNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhysicalAddress() { return physicalAddress; }
    public void setPhysicalAddress(String physicalAddress) { this.physicalAddress = physicalAddress; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // 🔥 NEW GETTER
    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    // 🔥 NEW SETTER
    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    @Override
    public String toString() {
        return "UserBean{userId=" + userId +
               ", roleName='" + roleName + '\'' +
               ", email='" + email + '\'' +
               ", locked=" + locked + '}';
    }
}