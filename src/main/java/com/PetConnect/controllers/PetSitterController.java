package com.PetConnect.controllers;

import com.PetConnect.entities.PetSitter;
import com.PetConnect.repositories.PetSitterRepository;
import com.PetConnect.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.PetConnect.repositories.ServiceRepository;
import com.PetConnect.entities.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/petsitters")
public class PetSitterController {
    @Autowired private ObjectMapper objectMapper;
    @Autowired
    private PetSitterRepository petSitterRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ServiceRepository serviceRepository;

    @PutMapping("/profile")
    public ResponseEntity<PetSitter> updateProfile(
        @RequestParam String specialty,
        @RequestParam(required = false) String certificates,
        @RequestParam(required = false) List<Long> servicesIds,
        @RequestParam(required = false) String dias,
        @RequestParam(required = false) String horarioInicio,
        @RequestParam(required = false) String horarioFim,
        @RequestParam(required = false) String servicePrices,
        @RequestParam(required = false) MultipartFile photo
    ) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        var userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        var user = userOpt.get();
        PetSitter petSitter;
        if (user instanceof PetSitter) {
            petSitter = (PetSitter) user;
        } else {
            petSitter = new PetSitter();
            petSitter.setId(user.getId());
            petSitter.setName(user.getName());
            petSitter.setEmail(user.getEmail());
            petSitter.setPhone(user.getPhone());
            petSitter.setCpf(user.getCpf());
            petSitter.setLogin(user.getLogin());
            petSitter.setPassword(user.getPassword());
            petSitter.setBirthDate(user.getBirthDate());
            petSitter.setAddress(user.getAddress());
            petSitter.setPhoto(user.getPhoto());
        }
        petSitter.setSpecialty(specialty);
        petSitter.setCertificates(certificates);
        if (servicesIds != null && !servicesIds.isEmpty()) {
            List<Service> selectedServices = serviceRepository.findAllById(servicesIds);
            petSitter.setServices(selectedServices);
        }
        if (dias != null && !dias.equals("[]") && horarioInicio != null && !horarioInicio.isBlank() && horarioFim != null && !horarioFim.isBlank()) {
            String disponibilidade = dias + "|" + horarioInicio + "-" + horarioFim;
            petSitter.setAvailability(disponibilidade);
        } else {
            petSitter.setAvailability(null);
        }
        if (servicePrices != null) {
            petSitter.setServicePrices(servicePrices);
        }
        if (photo != null && !photo.isEmpty()) {
            petSitter.setPhoto(photo.getBytes());
        }
        PetSitter saved = petSitterRepository.save(petSitter);
        return ResponseEntity.ok(saved);
    }

@GetMapping
public ResponseEntity<Map<String, Object>> listAll(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String city,
        @RequestParam(required = false) java.math.BigDecimal minPrice,
        @RequestParam(required = false) java.math.BigDecimal maxPrice,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    String searchTerm = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
    String cityTerm = (city != null && !city.trim().isEmpty()) ? city.trim() : null;

    List<PetSitter> candidatos = petSitterRepository.search(searchTerm, cityTerm);

    if (minPrice != null || maxPrice != null) {
        candidatos = candidatos.stream()
                .filter(ps -> hasPriceInRange(ps, minPrice, maxPrice))
                .toList();
    }

    // Paginação manual sobre a lista já filtrada
    int total = candidatos.size();
    int from = Math.min(page * size, total);
    int to = Math.min(from + size, total);
    List<PetSitter> pageContent = candidatos.subList(from, to);

    int totalPages = (int) Math.ceil((double) total / size);
    if (totalPages == 0) totalPages = 1;

    Map<String, Object> response = new LinkedHashMap<>();
    response.put("content", pageContent);
    response.put("page", page);
    response.put("size", size);
    response.put("totalElements", total);
    response.put("totalPages", totalPages);
    response.put("numberOfElements", pageContent.size());
    response.put("first", page == 0);
    response.put("last", page >= totalPages - 1);
    response.put("empty", pageContent.isEmpty());
    return ResponseEntity.ok(response);
}

/**
 * Verifica se algum dos preços praticados pela sitter (servicePrices JSON)
 * cai dentro da faixa [minPrice, maxPrice]. Limites nulos são ignorados.
 */
private boolean hasPriceInRange(PetSitter ps, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice) {
    if (ps.getServicePrices() == null || ps.getServicePrices().isBlank()) {
        return false;
    }
    try {
        Map<String, String> precos = objectMapper.readValue(
                ps.getServicePrices(),
                new com.fasterxml.jackson.core.type.TypeReference<Map<String, String>>() {}
        );
        for (String raw : precos.values()) {
            java.math.BigDecimal valor = new java.math.BigDecimal(raw);
            boolean acimaDoMin = minPrice == null || valor.compareTo(minPrice) >= 0;
            boolean abaixoDoMax = maxPrice == null || valor.compareTo(maxPrice) <= 0;
            if (acimaDoMin && abaixoDoMax) {
                return true;
            }
        }
    } catch (Exception e) {
        return false;
    }
    return false;
}

    @GetMapping("/me")
    public ResponseEntity<PetSitter> getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        var userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent() && userOpt.get() instanceof PetSitter) {
            return ResponseEntity.ok((PetSitter) userOpt.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/filter")
    public ResponseEntity<Map<String, Object>> filterByService(
            @RequestParam Long serviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<PetSitter> result = petSitterRepository.findByServiceId(serviceId, pageable);

        return ResponseEntity.ok(toPageResponse(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetSitter> getById(@PathVariable Long id) {
        return petSitterRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/{id}/photo", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> getPetSitterPhoto(@PathVariable Long id) {
        var userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.<byte[]>notFound().build();
        }
        byte[] photo = userOpt.get().getPhoto();
        if (photo == null || photo.length == 0) {
            return ResponseEntity.<byte[]>notFound().build();
        }
        return ResponseEntity.<byte[]>ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(photo);
    }

    private Map<String, Object> toPageResponse(Page<PetSitter> page) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", page.getContent());
        response.put("page", page.getNumber());
        response.put("size", page.getSize());
        response.put("totalElements", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());
        response.put("last", page.isLast());
        return response;
    }
}