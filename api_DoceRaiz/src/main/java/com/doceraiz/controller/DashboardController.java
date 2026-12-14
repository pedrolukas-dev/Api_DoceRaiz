
package com.doceraiz.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    @GetMapping("/resumo")
    public void consultarResumo() {
    }
}

