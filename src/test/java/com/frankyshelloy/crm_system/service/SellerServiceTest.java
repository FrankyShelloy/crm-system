package com.frankyshelloy.crm_system.service;

import com.frankyshelloy.crm_system.dto.SellerDTO;
import com.frankyshelloy.crm_system.entity.Seller;
import com.frankyshelloy.crm_system.repository.SellerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SellerServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private SellerService sellerService;

    @Test
    void testCreateSeller() {
        SellerDTO dto = new SellerDTO();
        dto.setName("Alex");

        Seller seller = new Seller();
        seller.setId(1L);
        seller.setName("Alex");

        when(sellerRepository.save(any(Seller.class))).thenReturn(seller);

        SellerDTO result = sellerService.createSeller(dto);

        assertNotNull(result.getId());
        assertEquals("Alex", result.getName());
    }

    @Test
    void testGetSellerById_NotFound() {
        when(sellerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> sellerService.getSellerById(99L));
    }

    @Test
    void testUpdateSeller() {
        Long sellerId = 1L;
        SellerDTO updateDto = new SellerDTO();
        updateDto.setName("Updated Name");
        updateDto.setContactInfo("updated@email.com");

        Seller existingSeller = new Seller();
        existingSeller.setId(sellerId);
        existingSeller.setName("Old Name");
        existingSeller.setContactInfo("old@email.com");

        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(existingSeller));
        when(sellerRepository.save(any(Seller.class))).thenReturn(existingSeller);

        SellerDTO result = sellerService.updateSeller(sellerId, updateDto);

        assertEquals("Updated Name", result.getName());
        assertEquals("updated@email.com", result.getContactInfo());
    }

    @Test
    void testDeleteSeller_Success() {
        Long sellerId = 1L;
        when(sellerRepository.existsById(sellerId)).thenReturn(true);

        sellerService.deleteSeller(sellerId);

        verify(sellerRepository).deleteById(sellerId);
    }

    @Test
    void testDeleteSeller_NotFound() {
        Long sellerId = 99L;
        when(sellerRepository.existsById(sellerId)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> sellerService.deleteSeller(sellerId));
    }

}