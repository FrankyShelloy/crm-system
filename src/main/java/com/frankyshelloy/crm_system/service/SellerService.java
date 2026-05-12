package com.frankyshelloy.crm_system.service;

import com.frankyshelloy.crm_system.dto.SellerDTO;
import com.frankyshelloy.crm_system.entity.Seller;
import com.frankyshelloy.crm_system.repository.SellerRepository;
import org.springframework.stereotype.Service;
import java.util.NoSuchElementException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SellerService {

    private final SellerRepository sellerRepository;

    public SellerService(SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    public SellerDTO createSeller(SellerDTO dto) {
        Seller seller = new Seller();
        seller.setName(dto.getName());
        seller.setContactInfo(dto.getContactInfo());
        seller.setRegistrationDate(LocalDateTime.now());

        Seller savedSeller = sellerRepository.save(seller);

        return mapToDTO(savedSeller);
    }

    public List<SellerDTO> getAllSellers() {
        List<Seller> sellers = sellerRepository.findAll();
        List<SellerDTO> dtos = new ArrayList<>();

        for (Seller seller : sellers) {
            dtos.add(mapToDTO(seller));
        }

        return dtos;
    }

    private SellerDTO mapToDTO(Seller seller) {
        SellerDTO dto = new SellerDTO();
        dto.setId(seller.getId());
        dto.setName(seller.getName());
        dto.setContactInfo(seller.getContactInfo());
        dto.setRegistrationDate(seller.getRegistrationDate());
        return dto;
    }
    public SellerDTO getSellerById(Long id) {
        Seller seller = sellerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Seller not found with id: " + id));
        return mapToDTO(seller);
    }

    public SellerDTO updateSeller(Long id, SellerDTO dto) {
        Seller seller = sellerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Seller not found with id: " + id));

        seller.setName(dto.getName());
        seller.setContactInfo(dto.getContactInfo());

        Seller updatedSeller = sellerRepository.save(seller);
        return mapToDTO(updatedSeller);
    }

    public void deleteSeller(Long id) {
        if (!sellerRepository.existsById(id)) {
            throw new NoSuchElementException("Seller not found with id: " + id);
        }
        sellerRepository.deleteById(id);
    }
}