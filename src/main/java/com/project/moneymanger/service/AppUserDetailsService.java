package com.project.moneymanger.service;

import java.util.Collection;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.project.moneymanger.entity.ProfileEntity;
import com.project.moneymanger.repository.profileRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

	private final profileRepo ProfileRepo;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		
		
		ProfileEntity existingProfile = ProfileRepo.findByEmail(email).orElseThrow(()->new UsernameNotFoundException( "profile not found with email"+email));
	return User.builder()
			.username(existingProfile.getEmail())
			.password(existingProfile.getPassword())
			.authorities(Collections.emptyList())
			.build();
	}
	

}
