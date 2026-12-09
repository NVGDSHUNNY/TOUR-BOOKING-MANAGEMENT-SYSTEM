package models;

public class Account {
    private int accountId;
    private String fullName;
    private String email;
    private String phone;
    private String password;
    private String role; // "ADMIN", "STAFF", "TOUR_GUIDE", "CUSTOMER"
    private boolean active;
    private String avatar;
    private String address;
    private boolean busy;
    private String busyInfo;

    public Account() {}

    public Account(int accountId, String fullName, String email, String phone, String password, String role, boolean active) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
        this.active = active;
    }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public int getUserId() { return accountId; }
    public void setUserId(int userId) { this.accountId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getFirstInitial() {
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName.trim().substring(0, 1).toUpperCase();
        }
        return "U";
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isBusy() { return busy; }
    public void setBusy(boolean busy) { this.busy = busy; }
    public String getBusyInfo() { return busyInfo; }
    public void setBusyInfo(String busyInfo) { this.busyInfo = busyInfo; }

    // Tiện ích phân quyền
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
    public boolean isStaff() { return "STAFF".equalsIgnoreCase(role); }
    public boolean isTourGuide() { return "TOUR_GUIDE".equalsIgnoreCase(role); }
    public boolean isCustomer() { return "CUSTOMER".equalsIgnoreCase(role); }
    public boolean isAdminOrStaff() { return isAdmin() || isStaff(); }
}
