package com.PetConnect.controllers;

import com.PetConnect.DTOs.CreateRatingDTO;
import com.PetConnect.entities.Appointment;
import com.PetConnect.entities.PetOwner;
import com.PetConnect.entities.Rating;
import com.PetConnect.entities.enums.AppointmentStatus;
import com.PetConnect.repositories.AppointmentRepository;
import com.PetConnect.repositories.PetOwnerRepository;
import com.PetConnect.repositories.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/ratings")
public class RatingController {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PetOwnerRepository petOwnerRepository;

    @PostMapping
    public ResponseEntity<?> createRating(@RequestBody CreateRatingDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<PetOwner> ownerOpt = petOwnerRepository.findByEmail(email);
        if (ownerOpt.isEmpty()) {
            return ResponseEntity.status(403).body("Apenas tutores podem avaliar atendimentos.");
        }

        if (dto.getGrade() == null || dto.getGrade() < 1 || dto.getGrade() > 5) {
            return ResponseEntity.badRequest().body("A nota deve ser entre 1 e 5 estrelas.");
        }

        if (dto.getAppointmentId() == null) {
            return ResponseEntity.badRequest().body("O atendimento é obrigatório.");
        }

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(dto.getAppointmentId());
        if (appointmentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Agendamento não encontrado.");
        }

        Appointment appointment = appointmentOpt.get();

        if (!appointment.getPetOwner().getId().equals(ownerOpt.get().getId())) {
            return ResponseEntity.status(403).body("Você só pode avaliar seus próprios atendimentos.");
        }

        if (appointment.getStatus() != AppointmentStatus.CONCLUIDO) {
            return ResponseEntity.badRequest().body("Apenas atendimentos concluídos podem ser avaliados.");
        }

        if (ratingRepository.existsByAppointmentId(dto.getAppointmentId())) {
            return ResponseEntity.badRequest().body("Este atendimento já foi avaliado.");
        }

        Rating rating = new Rating();
        rating.setAppointment(appointment);
        rating.setPetOwner(ownerOpt.get());
        rating.setPetSitter(appointment.getPetSitter());
        rating.setGrade(dto.getGrade());
        rating.setComment(dto.getComment());

        Rating saved = ratingRepository.save(rating);
        return ResponseEntity.ok(toResponse(saved));
    }

    @GetMapping("/petsitter/{petSitterId}")
    public ResponseEntity<?> getRatingsByPetSitter(@PathVariable Long petSitterId) {
        List<Rating> ratings = ratingRepository.findByPetSitterIdOrderByCreatedAtDesc(petSitterId);
        Double average = ratingRepository.findAverageGradeByPetSitterId(petSitterId);
        long count = ratingRepository.countByPetSitterId(petSitterId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("petSitterId", petSitterId);
        response.put("totalAvaliacoes", count);
        response.put("mediaAvaliacoes", average != null ? Math.round(average * 10.0) / 10.0 : null);
        response.put("avaliacoes", ratings.stream().map(this::toResponse).toList());

        return ResponseEntity.ok(response);
    }

    private Map<String, Object> toResponse(Rating r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("appointmentId", r.getAppointment() != null ? r.getAppointment().getId() : null);
        m.put("petOwnerId", r.getPetOwner() != null ? r.getPetOwner().getId() : null);
        m.put("petOwnerName", r.getPetOwner() != null ? r.getPetOwner().getName() : null);
        m.put("petSitterId", r.getPetSitter() != null ? r.getPetSitter().getId() : null);
        m.put("grade", r.getGrade());
        m.put("comment", r.getComment());
        m.put("createdAt", r.getCreatedAt());
        return m;
    }
}
