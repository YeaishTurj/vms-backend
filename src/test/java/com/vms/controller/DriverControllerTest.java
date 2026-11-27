package com.vms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vms.dto.DriverRequest;
import com.vms.dto.DriverResponse;
import com.vms.security.CustomUserDetailsService;
import com.vms.security.JwtAuthenticationEntryPoint;
import com.vms.security.JwtTokenProvider;
import com.vms.service.DriverService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DriverController.class)
class DriverControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DriverService driverService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private DriverResponse sampleDriver;

    @BeforeEach
    void setUp() {
        sampleDriver = new DriverResponse();
        sampleDriver.setId(1L);
        sampleDriver.setFullName("James Rhodes");
        sampleDriver.setLicenseNumber("DL-9001");
        sampleDriver.setPhone("+1 (555) 019-2831");
        sampleDriver.setEmail("rhodes@starkfleet.com");
        sampleDriver.setStatus("ACTIVE");
        sampleDriver.setExperienceYears(10);
        sampleDriver.setLicenseExpiryDate(LocalDate.now().plusYears(2));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /drivers returns paginated list of drivers")
    void getDrivers_shouldReturnPagedDrivers() throws Exception {
        when(driverService.getDrivers(any(Pageable.class), any(), any()))
                .thenReturn(new PageImpl<>(List.of(sampleDriver)));

        mockMvc.perform(get("/drivers")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fullName", is("James Rhodes")))
                .andExpect(jsonPath("$.content[0].licenseNumber", is("DL-9001")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /drivers creates a new driver")
    void createDriver_shouldReturnCreated() throws Exception {
        DriverRequest request = new DriverRequest(
                "James Rhodes",
                "DL-9001",
                "+1 (555) 019-2831",
                "rhodes@starkfleet.com",
                "ACTIVE",
                10,
                LocalDate.now().plusYears(2),
                "Stark Tower, NY"
        );

        when(driverService.createDriver(any(DriverRequest.class))).thenReturn(sampleDriver);

        mockMvc.perform(post("/drivers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.fullName", is("James Rhodes")));
    }

    @Test
    @WithMockUser
    @DisplayName("PUT /drivers/{id} updates existing driver")
    void updateDriver_shouldReturnUpdated() throws Exception {
        DriverRequest request = new DriverRequest(
                "James Rhodes",
                "DL-9001",
                "+1 (555) 019-2831",
                "rhodes@starkfleet.com",
                "ACTIVE",
                12,
                LocalDate.now().plusYears(3),
                "Stark Tower, NY"
        );

        when(driverService.updateDriver(eq(1L), any(DriverRequest.class))).thenReturn(sampleDriver);

        mockMvc.perform(put("/drivers/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("James Rhodes")));
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /drivers/{id} deletes driver and returns 204")
    void deleteDriver_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/drivers/1").with(csrf()))
                .andExpect(status().isNoContent());

        verify(driverService).deleteDriver(1L);
    }
}
