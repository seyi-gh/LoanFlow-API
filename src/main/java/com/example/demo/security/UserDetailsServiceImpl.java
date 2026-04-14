package com.example.demo.security;

import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

  private final UserRepository userRepo;

  @Override
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    return userRepo.findByEmailIgnoreCase(email)
      .map(u -> new User(
        u.getEmail(),
        u.getPassword(),
        List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))
      ))
      .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
  }
}