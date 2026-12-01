package com.petshelter.repository;

import com.petshelter.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findAllByOrderByIdAsc();

    @Query("select c from Client c order by c.fullName")
    List<User> findClients();

    @Query("select a from Admin a order by a.fullName")
    List<User> findAdmins();
}
