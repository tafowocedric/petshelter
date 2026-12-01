package com.petshelter.model;

import com.petshelter.enums.UserRole;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {
    protected Admin() {}

    public Admin(String username, String password, String fullName, String email, String phone) {
        super(username, password, fullName, email, phone);
    }

    @Override
    public UserRole getRole() {
        return UserRole.ADMIN;
    }

}