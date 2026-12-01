package com.petshelter.repository;

import com.petshelter.enums.AnimalStatus;
import com.petshelter.enums.Species;
import com.petshelter.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {
    List<Animal> findAllByOrderByIdAsc();

    Optional<Animal> findByNameIgnoreCase(String name);

    List<Animal> findBySpeciesOrderByName(Species species);

    List<Animal> findByStatusOrderByArrivalDateDesc(AnimalStatus status);

    List<Animal> findBySpeciesAndStatusOrderByName(Species species, AnimalStatus status);

    long countByStatus(AnimalStatus status);
}
