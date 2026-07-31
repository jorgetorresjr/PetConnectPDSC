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

    @Query("SELECT ps FROM PetSitter ps JOIN ps.services s WHERE s.id = :serviceId")
    Page<PetSitter> findByServiceId(@Param("serviceId") Long serviceId, Pageable pageable);

    // Busca unificada: termo livre (nome/descrição do serviço) e/ou cidade.
    // Ambos os parâmetros são opcionais (passe null pra ignorar o filtro).
    @Query("SELECT DISTINCT ps FROM PetSitter ps LEFT JOIN ps.services s WHERE " +
           "(:search IS NULL OR LOWER(s.nome) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "  OR LOWER(s.descricao) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:city IS NULL OR LOWER(ps.address.city) = LOWER(:city))")
    List<PetSitter> search(@Param("search") String search, @Param("city") String city);

}