package com.frankyshelloy.crm_system.controller;

import com.frankyshelloy.crm_system.service.SellerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SellerController.class)
class SellerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SellerService sellerService;

    @Test
    void testGetAllSellers() throws Exception {
        mockMvc.perform(get("/api/sellers"))
                .andExpect(status().isOk());
    }

    @Test
    void testCreateSeller() throws Exception {
        mockMvc.perform(post("/api/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Test Seller\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetSellerById() throws Exception {
        mockMvc.perform(get("/api/sellers/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateSeller() throws Exception {
        mockMvc.perform(put("/api/sellers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Updated Name\", \"contactInfo\": \"updated@email.com\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteSeller() throws Exception {
        mockMvc.perform(delete("/api/sellers/1"))
                .andExpect(status().isOk());
    }

}