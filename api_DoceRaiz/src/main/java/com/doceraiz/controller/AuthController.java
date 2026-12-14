
package com.doceraiz.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @PostMapping("/login")
    public void login() {
    }

    @PostMapping("/register")
    public void register() {
    }

    @PostMapping("/refresh")
    public void refresh() {
    }

    @PostMapping("/logout")
    public void logout() {
    }

    @GetMapping("/me")
    public void getCurrentUser() {
    }
}
