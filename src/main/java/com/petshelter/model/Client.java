package com.petshelter.model;

import com.petshelter.enums.UserRole;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CLIENT")
public class Client extends User {
    protected Client() {}

    public Client(String username, String password, String fullName, String email, String phone) {
        super(username, password, fullName, email, phone);
    }

    @Override
    public UserRole getRole() {
        return UserRole.CLIENT;
    }
}