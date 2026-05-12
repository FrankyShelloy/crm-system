package com.frankyshelloy.crm_system.controller;

import com.frankyshelloy.crm_system.dto.SellerDTO;
import com.frankyshelloy.crm_system.service.SellerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @PostMapping
    public SellerDTO create(@RequestBody SellerDTO dto) {
        return sellerService.createSeller(dto);
    }

    @GetMapping
    public List<SellerDTO> getAll() {
        return sellerService.getAllSellers();
    }

    @GetMapping("/{id}")
    public SellerDTO getById(@PathVariable Long id) {
        return sellerService.getSellerById(id);
    }

    @PutMapping("/{id}")
    public SellerDTO update(@PathVariable Long id, @RequestBody SellerDTO dto) {
        return sellerService.updateSeller(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        sellerService.deleteSeller(id);
    }
}