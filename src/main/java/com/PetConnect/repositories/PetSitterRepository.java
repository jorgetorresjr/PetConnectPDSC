package com.PetConnect.repositories;

import com.PetConnect.entities.PetSitter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface PetSitterRepository extends JpaRepository<PetSitter, Long> {

    @Query("SELECT ps FROM PetSitter ps JOIN ps.services s WHERE s.id = :serviceId")
    List<PetSitter> findByServiceId(@Param("serviceId") Long serviceId);

    @Query("SELECT DISTINCT ps FROM PetSitter ps JOIN ps.services s WHERE LOWER(s.nome) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(s.descricao) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<PetSitter> findByServiceNameOrDescription(@Param("search") String search);

    @Query("SELECT ps FROM PetSitter ps JOIN ps.services s WHERE s.id = :serviceId")
    Page<PetSitter> findByServiceId(@Param("serviceId") Long serviceId, Pageable pageable);

    @Query("SELECT DISTINCT ps FROM PetSitter ps JOIN ps.services s WHERE LOWER(s.nome) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(s.descricao) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<PetSitter> findByServiceNameOrDescription(@Param("search") String search, Pageable pageable);

}