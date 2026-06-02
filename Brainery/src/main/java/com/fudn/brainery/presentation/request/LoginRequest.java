package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "{validation.email_required}")
    @Email(message = "{validation.email_invalid}")
    private String email;

    @NotBlank(message = "{validation.password_required}")
    private String password;

    private DeviceInfoRequest deviceInfo;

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

    public DeviceInfoRequest getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfoRequest deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
}
