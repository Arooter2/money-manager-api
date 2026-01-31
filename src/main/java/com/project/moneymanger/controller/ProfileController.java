package com.project.moneymanger.controller;

import com.project.moneymanger.dto.AuthDTO;
import com.project.moneymanger.dto.profileDTO;
import com.project.moneymanger.service.ProfileService;
import lombok.RequiredArgsConstructor;

import java.security.PublicKey;
import java.util.Map;

import javax.crypto.interfaces.DHPublicKey;

import org.hibernate.query.ReturnableType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<profileDTO>registerProfile(@RequestBody profileDTO ProfileDTO)
    {
        profileDTO registeredProfile = profileService.registerProfile(ProfileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile);
    }
    
    @GetMapping("/activation")
    public ResponseEntity<String> activateProfile(@RequestParam String token)
    {
    	boolean isActivated=profileService.activateProfile(token);
    	if(isActivated)
    	{
    		return ResponseEntity.ok("profile activate successfully");
    	}
    	else {
    		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("activation token not found or already used");
    	}
    }

    @PostMapping("/login")
   public ResponseEntity<Map<String, Object>>login(@RequestBody AuthDTO authDTO ){
   try {
	   if(!profileService.isAccountActive(authDTO.getEmail()))
	   {
		   return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
				   "message","account is not activate first activate your account."));
	   }
	   Map<String, Object> response = profileService.authenticateAndGenerateToken(authDTO);
	   return ResponseEntity.ok(response);
	   
   }
   catch (Exception e) {
	return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map
			.of("message",e.getMessage()));// TODO: handle exception
   			}
    }
   
   
}