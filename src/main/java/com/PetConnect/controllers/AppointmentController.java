package com.PetConnect.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.PetConnect.DTOs.CreateAppointmentDTO;
import com.PetConnect.entities.Appointment;
import com.PetConnect.entities.Pet;
import com.PetConnect.entities.PetOwner;
import com.PetConnect.entities.PetSitter;
import com.PetConnect.entities.Service;
import com.PetConnect.entities.enums.AppointmentStatus;
import com.PetConnect.repositories.AppointmentRepository;
import com.PetConnect.repositories.PetOwnerRepository;
import com.PetConnect.repositories.PetRepository;
import com.PetConnect.repositories.PetSitterRepository;
import com.PetConnect.repositories.ServiceRepository;
import com.PetConnect.repositories.UserRepository;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PetOwnerRepository petOwnerRepository;

    @Autowired
    private PetSitterRepository petSitterRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping
    public ResponseEntity<?> createAppointment(@RequestBody CreateAppointmentDTO dto) {
        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();

        Optional<PetOwner> ownerOpt = petOwnerRepository.findByEmail(email);
        if (ownerOpt.isEmpty()) {
            return ResponseEntity.status(403).body("Apenas tutor pode solicitar agendamento.");
        }

        LocalDate serviceDate = LocalDate.parse(dto.getServiceDate());
        LocalTime serviceTime = LocalTime.parse(dto.getServiceTime());

        Optional<Pet> petOpt = petRepository.findById(dto.getPetId());
        if (petOpt.isEmpty())
            return ResponseEntity.badRequest().body("Pet não encontrado.");

        Optional<PetSitter> sitterOpt = petSitterRepository.findById(dto.getPetSitterId());
        if (sitterOpt.isEmpty())
            return ResponseEntity.badRequest().body("Pet sitter não encontrado.");

        Optional<Service> serviceOpt = serviceRepository.findById(dto.getServiceId());
        if (serviceOpt.isEmpty())
            return ResponseEntity.badRequest().body("Serviço não encontrado.");

        PetOwner owner = ownerOpt.get();
        Pet pet = petOpt.get();
        PetSitter sitter = sitterOpt.get();
        Service service = serviceOpt.get();

        if (pet.getOwner() == null || !pet.getOwner().getId().equals(owner.getId())) {
            return ResponseEntity.status(403).body("Você só pode agendar usando um pet seu.");
        }

        boolean serviceOffered = sitter.getServices() != null
                && sitter.getServices().stream().anyMatch(s -> s.getId().equals(service.getId()));

        if (!serviceOffered) {
            return ResponseEntity.badRequest().body("O serviço selecionado não é oferecido por este profissional.");
        }

        LocalDateTime agendamento = LocalDateTime.of(serviceDate, serviceTime);
        if (!agendamento.isAfter(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("A data e hora do agendamento devem ser no futuro.");
        }

        // Resolve o preço praticado pela sitter para esse serviço (fallback: preço base)
        BigDecimal price = resolveServicePrice(sitter, service);

        Appointment appointment = new Appointment();
        appointment.setPetOwner(owner);
        appointment.setPetSitter(sitter);
        appointment.setPet(pet);
        appointment.setService(service);
        appointment.setServiceDate(serviceDate);
        appointment.setServiceTime(serviceTime);
        appointment.setStatus(AppointmentStatus.PENDENTE);
        appointment.setServicePrice(price);

        Appointment saved = appointmentRepository.save(appointment);
        return ResponseEntity.ok(toResponse(saved));
    }

    @GetMapping("/petsitter")
    public ResponseEntity<Map<String, Object>> listForPetSitter(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Appointment> result = appointmentRepository.findByPetSitterEmail(email, pageable);

        return ResponseEntity.ok(toPageResponse(result));
    }

    @GetMapping("/my")
    public ResponseEntity<?> listForPetOwner(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();

        Optional<PetOwner> ownerOpt = petOwnerRepository.findByEmail(email);
        if (ownerOpt.isEmpty()) {
            return ResponseEntity.status(403).build();
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Appointment> result = appointmentRepository.findByPetOwnerId(ownerOpt.get().getId(), pageable);

        return ResponseEntity.ok(toPageResponse(result));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status) {
        System.out.println("[DEBUG] updateAppointmentStatus chamado - id=" + id + " status=" + status);
        if (status != AppointmentStatus.ACEITO && status != AppointmentStatus.RECUSADO) {
            return ResponseEntity.badRequest().body("Status inválido. Use ACEITO ou RECUSADO.");
        }

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Agendamento não encontrado.");
        }

        Appointment appointment = appointmentOpt.get();

        if (appointment.getStatus() != AppointmentStatus.PENDENTE) {
            return ResponseEntity.badRequest().body("Somente solicitações PENDENTE podem ser alteradas.");
        }

        appointment.setStatus(status);
        Appointment saved = appointmentRepository.save(appointment);
        return ResponseEntity.ok(toResponse(saved));
    }

    private void appendStatusHistory(Appointment a, String displayStatus) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
        String date = a.getServiceDate() != null ? a.getServiceDate().format(df) : "-";
        String time = a.getServiceTime() != null ? a.getServiceTime().format(tf) : "-";
        String entry = String.format("DATA: %s %s - %s", date, time, displayStatus);
        String hist = a.getStatusHistory();
        a.setStatusHistory((hist == null || hist.isEmpty()) ? entry : hist + "\n" + entry);
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<?> startAppointment(@PathVariable Long id) {
        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isEmpty())
            return ResponseEntity.badRequest().body("Agendamento não encontrado.");

        Appointment a = appointmentOpt.get();
        if (a.getPetSitter() == null || !email.equals(a.getPetSitter().getEmail())) {
            return ResponseEntity.status(403).body("Apenas o petsitter responsável pode iniciar.");
        }
        if (a.getStatus() != AppointmentStatus.ACEITO) {
            return ResponseEntity.badRequest().body("Somente agendamentos ACEITOS podem ser iniciados.");
        }

        a.setStatus(AppointmentStatus.EM_ANDAMENTO);
        appendStatusHistory(a, "EM ANDAMENTO");
        Appointment saved = appointmentRepository.save(a);
        return ResponseEntity.ok(toResponse(saved));
    }

    @PutMapping("/{id}/finish")
    public ResponseEntity<?> finishAppointment(@PathVariable Long id) {
        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isEmpty())
            return ResponseEntity.badRequest().body("Agendamento não encontrado.");

        Appointment a = appointmentOpt.get();
        if (a.getPetSitter() == null || !email.equals(a.getPetSitter().getEmail())) {
            return ResponseEntity.status(403).body("Apenas o petsitter responsável pode finalizar.");
        }
        if (a.getStatus() != AppointmentStatus.EM_ANDAMENTO) {
            return ResponseEntity.badRequest().body("Somente agendamentos EM ANDAMENTO podem ser finalizados.");
        }

        a.setStatus(AppointmentStatus.CONCLUIDO);
        appendStatusHistory(a, "FINALIZADO");
        Appointment saved = appointmentRepository.save(a);
        return ResponseEntity.ok(toResponse(saved));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {

        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);

        if (appointmentOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Agendamento não encontrado.");
        }

        Appointment appointment = appointmentOpt.get();

        if (appointment.getPetOwner() == null ||
                !email.equals(appointment.getPetOwner().getEmail())) {

            return ResponseEntity.status(403)
                    .body("Apenas o tutor pode cancelar.");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDENTE) {
            return ResponseEntity.badRequest()
                    .body("Somente agendamentos pendentes podem ser cancelados.");
        }

        appointment.setStatus(AppointmentStatus.RECUSADO);

        appendStatusHistory(
                appointment,
                "CANCELADO PELO TUTOR");

        Appointment saved = appointmentRepository.save(appointment);

        return ResponseEntity.ok(toResponse(saved));
    }

    /**
     * Resolve o preço que a pet sitter cobra por um serviço específico,
     * lendo o JSON armazenado em PetSitter.servicePrices (ex: {"1":"20"}).
     * Se a sitter não tiver precificado esse serviço, cai para o precoBase.
     */
    private BigDecimal resolveServicePrice(PetSitter sitter, Service service) {
        if (sitter != null && sitter.getServicePrices() != null && !sitter.getServicePrices().isBlank()) {
            try {
                Map<String, String> prices = objectMapper.readValue(
                        sitter.getServicePrices(),
                        new TypeReference<Map<String, String>>() {}
                );
                String raw = prices.get(String.valueOf(service.getId()));
                if (raw != null && !raw.isBlank()) {
                    return new BigDecimal(raw);
                }
            } catch (Exception e) {
                // JSON inválido/malformado - cai no fallback abaixo
            }
        }
        return service.getPrecoBase();
    }

    private Map<String, Object> toPageResponse(Page<Appointment> page) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", page.getContent().stream().map(this::toResponse).toList());
        response.put("page", page.getNumber());
        response.put("size", page.getSize());
        response.put("totalElements", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());
        response.put("last", page.isLast());
        return response;
    }

    private Map<String, Object> toResponse(Appointment a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("status", a.getStatus());
        m.put("serviceDate", a.getServiceDate());
        m.put("serviceTime", a.getServiceTime());
        m.put("serviceId", a.getService() != null ? a.getService().getId() : null);
        m.put("serviceName", a.getService() != null ? a.getService().getNome() : null);
        m.put("servicePrice", a.getServicePrice());
        m.put("petId", a.getPet() != null ? a.getPet().getId() : null);
        m.put("petName", a.getPet() != null ? a.getPet().getName() : null);
        m.put("petOwnerId", a.getPetOwner() != null ? a.getPetOwner().getId() : null);
        m.put("petOwnerName", a.getPetOwner() != null ? a.getPetOwner().getName() : null);
        m.put("petSitterId", a.getPetSitter() != null ? a.getPetSitter().getId() : null);
        m.put("petSitterName", a.getPetSitter() != null ? a.getPetSitter().getName() : null);
        m.put("createdAt", a.getCreatedAt());
        m.put("history", a.getStatusHistory());
        return m;
    }
}