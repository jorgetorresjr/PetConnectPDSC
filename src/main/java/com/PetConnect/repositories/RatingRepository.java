package com.PetConnect.repositories;

import com.PetConnect.entities.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByPetSitterIdOrderByCreatedAtDesc(Long petSitterId);

    Optional<Rating> findByAppointmentId(Long appointmentId);

    boolean existsByAppointmentId(Long appointmentId);

    @Query("SELECT AVG(r.grade) FROM Rating r WHERE r.petSitter.id = :petSitterId")
    Double findAverageGradeByPetSitterId(@Param("petSitterId") Long petSitterId);

    long countByPetSitterId(Long petSitterId);
}
