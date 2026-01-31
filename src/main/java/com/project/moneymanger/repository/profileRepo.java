package com.project.moneymanger.repository;

import com.project.moneymanger.entity.ProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface profileRepo extends JpaRepository <ProfileEntity,Long>{
    Optional<ProfileEntity> findByEmail(String email);
    
    Optional<ProfileEntity> findByActivationToken(String activationToken);
}
