package com.recurrent.projectB.common.security;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.recurrent.projectB.entity.Admin;
import com.recurrent.projectB.repository.AdminRepository;

@Service
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    public AdminUserDetailsService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public LoginUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("admin not found"));
        return new LoginUserDetails(admin.getAdminId(), admin.getUsername(), admin.getUsername(),
                admin.getPasswordHash(), LoginUserDetails.Role.ADMIN);
    }
}