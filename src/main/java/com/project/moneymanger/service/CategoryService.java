package com.project.moneymanger.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.moneymanger.dto.CategoryDTO;
import com.project.moneymanger.entity.CategoryEntity;
import com.project.moneymanger.entity.ProfileEntity;
import com.project.moneymanger.repository.CategoryRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

	@Autowired
	private final ProfileService profileService;
	@Autowired
	private final CategoryRepo categoryRepo;
	
	
	public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
	
		ProfileEntity profile= profileService.getCurrentProfile();
		if(categoryRepo.existsByNameAndProfileId(categoryDTO.getName(),profile.getId() ))
		{
			throw new RuntimeException("Category with this name is already exists");
		}
	CategoryEntity newCategory = toEntity(categoryDTO, profile);
	newCategory=categoryRepo.save(newCategory);
	return toDTO(newCategory);
	}
	
	//get Categories by current user
	public List<CategoryDTO> getCategoriesForCurrentUser()
	{
		ProfileEntity profile = profileService.getCurrentProfile();
		List<CategoryEntity> categories= categoryRepo.findByProfileId(profile.getId());
		return categories.stream().map(this::toDTO).toList();
	}
	
	//get categories by type
	public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type)
	{
		ProfileEntity profile = profileService.getCurrentProfile();
	List<CategoryEntity> entities =	categoryRepo.findByTypeAndProfileId(type, profile.getId());
		return entities.stream().map(this::toDTO).toList();
	}
	public CategoryDTO updateCategory(Long categoryId,CategoryDTO dto)
	{
		ProfileEntity profileEntity= profileService.getCurrentProfile();
	CategoryEntity existingCategory =	categoryRepo.findByIdAndProfileId(categoryId, profileEntity.getId()).orElseThrow(()-> new RuntimeException("Category not found"));
	existingCategory.setName(dto.getName());
	existingCategory.setIcon(dto.getIcon());
      existingCategory=	categoryRepo.save(existingCategory);
      return toDTO(existingCategory);	}
	
	
	private CategoryEntity toEntity(CategoryDTO categoryDTO,ProfileEntity profile)
	{
		
		return CategoryEntity.builder()
				.name(categoryDTO.getName())
				.icon(categoryDTO.getIcon())
				.profile(profile)
				.type(categoryDTO.getType())
				
				.build();
		
	}
	private CategoryDTO toDTO(CategoryEntity entity)
	{
		return CategoryDTO.builder()
				.id(entity.getId())
				.profileId(entity.getProfile() != null ? entity.getProfile().getId(): null)
				.name(entity.getName())
				.icon(entity.getIcon())
				.createdAt(entity.getCreatedAt())
				.updatedAt(entity.getUpdatedAt())
				.type(entity.getType())
				.build();
	}
	
		
	
}
