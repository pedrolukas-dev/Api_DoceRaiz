
package com.doceraiz.controller;

import com.doceraiz.dto.dashboard.DashboardResponseDTO;
import com.doceraiz.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/resumo")
    public ResponseEntity<DashboardResponseDTO> consultarResumo() {

        DashboardResponseDTO resumo = dashboardService.obterResumo();

        return ResponseEntity.ok(resumo);
    }
}
