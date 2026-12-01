package com.petshelter.repository;

import com.petshelter.enums.AdoptionStatus;
import com.petshelter.model.Adoption;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AdoptionRepository extends JpaRepository<Adoption, Integer> {
    @EntityGraph(attributePaths = {"animal", "client"})
    List<Adoption> findAllByOrderByAdoptionDateDescIdDesc();

    @EntityGraph(attributePaths = {"animal", "client"})
    List<Adoption> findByStatusOrderByAdoptionDateDesc(AdoptionStatus status);

    @EntityGraph(attributePaths = {"animal", "client"})
    List<Adoption> findByClient_IdOrderByAdoptionDateDesc(Integer clientId);

    boolean existsByAnimal_IdAndStatusIn(Integer animalId, Collection<AdoptionStatus> statuses);

    long countByStatus(AdoptionStatus status);
}
