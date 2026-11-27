package com.vms.controller;

import com.vms.dto.DashboardSummaryResponse;
import com.vms.security.CustomUserDetailsService;
import com.vms.security.JwtAuthenticationEntryPoint;
import com.vms.security.JwtTokenProvider;
import com.vms.service.DashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser
    @DisplayName("GET /dashboard/summary returns aggregated fleet metrics")
    void getSummary_shouldReturnMetrics() throws Exception {
        DashboardSummaryResponse summary = new DashboardSummaryResponse();
        summary.setTotalVehicles(17);
        summary.setActiveVehicles(12);
        summary.setMaintenanceVehicles(2);
        summary.setInactiveVehicles(3);
        summary.setTotalDrivers(5);
        summary.setAssignedDrivers(3);
        summary.setTotalDocuments(10);
        summary.setExpiredDocuments(1);
        summary.setExpiringSoonDocuments(2);
        summary.setTotalMaintenanceRecords(6);
        summary.setTotalMaintenanceCost(new BigDecimal("3500.00"));

        when(dashboardService.getSummary()).thenReturn(summary);

        mockMvc.perform(get("/dashboard/summary")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicles", is(17)))
                .andExpect(jsonPath("$.activeVehicles", is(12)))
                .andExpect(jsonPath("$.maintenanceVehicles", is(2)))
                .andExpect(jsonPath("$.totalDrivers", is(5)))
                .andExpect(jsonPath("$.expiredDocuments", is(1)))
                .andExpect(jsonPath("$.expiringSoonDocuments", is(2)))
                .andExpect(jsonPath("$.totalMaintenanceRecords", is(6)));
    }
}
