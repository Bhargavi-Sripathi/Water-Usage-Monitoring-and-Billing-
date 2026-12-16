package com.wm.wm.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminRegisterRequest {

    private String communityName;

    private String username;

    private String fullName;

    private String email;

    private String mobile;

    private String password;

    private String confirmPassword;
}