package com.project.moneymanger.service;

import com.project.moneymanger.dto.AuthDTO;
import com.project.moneymanger.dto.profileDTO;

import com.project.moneymanger.entity.ProfileEntity;
import com.project.moneymanger.repository.profileRepo;
import com.project.moneymanger.util.JWTUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.PrivateKey;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    @Autowired
    private final profileRepo ProfileRepo;
    @Autowired
    private final EmailService emailService;
    @Autowired
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;
    


    public profileDTO registerProfile(profileDTO ProfileDTO)
    {
        ProfileEntity newProfile=toEntity(ProfileDTO);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        
        newProfile = ProfileRepo.save(newProfile);
        
        
        String activationLink="http://localhost:8080/api/v1.0/activation?token="+ newProfile.getActivationToken();
        String subject="activate yout money manager account";
        String body="click on the following link to activate your account"+activationLink;
        emailService.sendEmail(newProfile.getEmail(), subject, body);
        return toDTO(newProfile);
        
    }
    public ProfileEntity toEntity(profileDTO ProfileDTO)
    {
        return ProfileEntity.builder()
                .id(ProfileDTO.getId())
                .fullName(ProfileDTO.getFullName())
                .email(ProfileDTO.getEmail())

                .password(passwordEncoder.encode(ProfileDTO.getPassword()))
                .profileImageUrl(ProfileDTO.getProfileImageUrl())
                .createdAt(ProfileDTO.getCreatedAt())
                .updatesAt(ProfileDTO.getUpdatesAt())
                .build();
    }
    public profileDTO toDTO(ProfileEntity profileEntity)
    {
        return profileDTO.builder()
                .id(profileEntity.getId())
                .fullName(profileEntity.getFullName())
                .email(profileEntity.getEmail())


                .profileImageUrl(profileEntity.getProfileImageUrl())
                .createdAt(profileEntity.getCreatedAt())
                .updatesAt(profileEntity.getUpdatesAt())
                .build();
    }
    @Transactional
    public boolean activateProfile(String activationToken)
    {
    	return ProfileRepo.findByActivationToken(activationToken)
    			.map(profile->{
    				profile.setIsActive(true);
    				return true;
    			}).orElse(false);
    }
    
    public boolean isAccountActive(String email)
    {
    	return ProfileRepo.findByEmail(email)
    			.map(ProfileEntity::getIsActive)
    			.orElse(false);
    }
    public ProfileEntity getCurrentProfile() {
    	Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
    	return ProfileRepo.findByEmail(authentication.getName())
    			.orElseThrow(()-> new UsernameNotFoundException("profile not found with email"+authentication.getName()));
    }

public profileDTO getPublicProfile(String email)
{
	ProfileEntity currentUser =null;
	if(email==null)
	{
		getCurrentProfile();
	}else {
		currentUser=ProfileRepo.findByEmail(email)
				.orElseThrow(()-> new UsernameNotFoundException("profile not find with email "+ email));
	}
	return profileDTO.builder()
			.id(currentUser.getId())
			.email(currentUser.getEmail())
			.fullName(currentUser.getFullName())
			.createdAt(currentUser.getCreatedAt())
			.updatesAt(currentUser.getUpdatesAt())
			.build();
}
public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
	try {
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));
		String token = jwtUtil.generateToken(authDTO.getEmail());
		return Map.of(
				"token",token,
				"user",getPublicProfile(authDTO.getEmail()));
	}catch (Exception e) {
		throw new RuntimeException("invalid email and password");
	}
}
}
