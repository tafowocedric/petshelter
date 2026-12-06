package com.petshelter.security;

import com.petshelter.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ShelterUserDetailsService implements UserDetailsService {
    private final UserRepository userRepo;

    public ShelterUserDetailsService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String name = username == null ? "" : username.trim();
        return userRepo.findByUsername(name)
                .map(ShelterUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException(name));
    }
}
