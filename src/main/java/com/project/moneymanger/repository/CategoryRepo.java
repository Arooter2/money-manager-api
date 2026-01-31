package com.project.moneymanger.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.moneymanger.entity.CategoryEntity;

public interface CategoryRepo extends JpaRepository<CategoryEntity, Long> {
	List<CategoryEntity> findByProfileId(Long profileId);
	
	Optional<CategoryEntity> findByIdAndProfileId(Long id,Long profileId);
	
	List<CategoryEntity> findByTypeAndProfileId(String type,Long ProfileId);
	
	

	boolean existsByNameAndProfileId(String name, Long id);

}
