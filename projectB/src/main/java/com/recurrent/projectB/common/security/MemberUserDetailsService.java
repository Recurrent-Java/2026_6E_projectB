package com.recurrent.projectB.common.security;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.repository.UserRepository;

@Service
public class MemberUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public MemberUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public LoginUserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .filter(u -> User.STATUS_ACTIVE.equals(u.getStatus()))   // 退会済みはログイン不可
                .orElseThrow(() -> new UsernameNotFoundException("member not found"));
        return new LoginUserDetails(user.getUserId(), user.getName(), user.getEmail(),
                user.getPasswordHash(), LoginUserDetails.Role.MEMBER);
    }
}