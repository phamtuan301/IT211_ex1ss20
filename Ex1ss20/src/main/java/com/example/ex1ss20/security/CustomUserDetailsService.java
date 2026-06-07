package com.example.ex1ss20.security;

import com.example.ex1ss20.entity.Employee;
import com.example.ex1ss20.entity.Role;
import com.example.ex1ss20.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Employee employee =
                employeeRepository.findByUsername(username)
                        .orElseThrow(
                                () -> new UsernameNotFoundException("Not found")
                        );

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(employee.getUsername())
                .password(employee.getPassword())
                .authorities(
                        employee.getRoles()
                                .stream()
                                .map(role ->
                                        new SimpleGrantedAuthority(role.getRoleName()))
                                .toList()
                )
                .build();
    }
}
