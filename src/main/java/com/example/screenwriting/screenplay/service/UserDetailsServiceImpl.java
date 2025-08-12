package com.example.screenwriting.screenplay.service;

import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.repository.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
       User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        
        Collection<SimpleGrantedAuthority> authorities = user.getRoles().stream()
        		.map(role-> new SimpleGrantedAuthority(role.name()))
        		.toList();
        
        
      return new org.springframework.security.core.userdetails.User(user.getEmail() ,user.getPassword(),authorities) ;
          
    }
}
