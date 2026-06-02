package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "{validation.full_name_required}")
    private String fullName;

    @NotBlank(message = "{validation.email_required}")
    @Email(message = "{validation.email_invalid}")
    private String email;

    @NotBlank(message = "{validation.password_required}")
    @Size(min = 6, max = 100, message = "{validation.password_size}")
    private String password;

    private String phoneNumber;

    private DeviceInfoRequest deviceInfo;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public DeviceInfoRequest getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfoRequest deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
}
