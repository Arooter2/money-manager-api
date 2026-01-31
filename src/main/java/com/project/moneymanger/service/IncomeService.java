package com.project.moneymanger.service;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.project.moneymanger.dto.ExpenseDTO;
import com.project.moneymanger.dto.IncomeDTO;
import com.project.moneymanger.entity.CategoryEntity;
import com.project.moneymanger.entity.ExpenseEntity;
import com.project.moneymanger.entity.IncomeEntity;
import com.project.moneymanger.entity.ProfileEntity;
import com.project.moneymanger.repository.CategoryRepo;
import com.project.moneymanger.repository.IncomeRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IncomeService {
	
	private final CategoryRepo categoryRepo;
	private final IncomeRepo incomeRepo;
	private final ProfileService profileService;
	
	public IncomeDTO addIncome(IncomeDTO dto)
	{
			ProfileEntity profile = profileService.getCurrentProfile();	
	
				CategoryEntity category =categoryRepo.findById(dto.getCategoryId()).orElseThrow(()-> new RuntimeException("category not found"));
	
				IncomeEntity newIncome = toEntity(dto,profile,category);
	
				newIncome=incomeRepo.save(newIncome);
				
				return toDTO(newIncome);
	}
	public List<IncomeDTO> getCurrentMonthIncomeForCurrentUser()
	{
		ProfileEntity profile = profileService.getCurrentProfile();
		LocalDate now=LocalDate.now();
		LocalDate startDate=now.withDayOfMonth(1);
		LocalDate endDate=now.withDayOfMonth(now.lengthOfMonth());
		
		List<IncomeEntity> list=incomeRepo.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate);
		
		return list.stream().map(this::toDTO).toList();
	}
	public void deleteIncome(Long incomeId)
	{
		ProfileEntity profile=profileService.getCurrentProfile();
		IncomeEntity entity= incomeRepo.findById(incomeId).orElseThrow(()-> new RuntimeException("income not found"));
		if(!entity.getProfile().getId().equals(profile.getId()))
		{
			throw new RuntimeException("unathorized delete the income");
		}
		incomeRepo.delete(entity);
	}

	public List<IncomeDTO> getLatest5IncomeForCurrentUser()
	{
		ProfileEntity profile = profileService.getCurrentProfile();
List<IncomeEntity>list=	incomeRepo.findTop5ByProfileIdOrderByDateDesc(profile.getId());	
	return list.stream().map(this::toDTO).toList();
	}
	
	public BigDecimal getTotalIncomeForCurrentUser() {
		
		ProfileEntity profile = profileService.getCurrentProfile();
		BigDecimal total	= incomeRepo.findTotalIncomeByProfileId(profile.getId());
		return total != null ? total : BigDecimal.ZERO;
		}
	
	//filter expense
		public List<IncomeDTO> filterIncomes(LocalDate startDate,LocalDate endDate,String keyword,Sort sort)
		{
			ProfileEntity profile = profileService.getCurrentProfile();
			List<IncomeEntity> list = incomeRepo.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase( profile.getId(),startDate, endDate, keyword,sort);
			return list.stream().map(this::toDTO).toList();
		}
	
	
	private IncomeEntity toEntity(IncomeDTO dto,ProfileEntity profile,CategoryEntity category)
	{
		return IncomeEntity.builder()
				.name(dto.getName())
				.icon(dto.getIcon())
				.amount(dto.getAmount())
				.date(dto.getDate())
				.profile(profile)
				.categoryEntity(category)
				.build();
	}
	
	private IncomeDTO toDTO(IncomeEntity entity)
	{
		return IncomeDTO.builder()
		.id(entity.getId())
		.name(entity.getName())
		.icon(entity.getIcon())
		.categoryId(entity.getCategoryEntity()!=null ? entity.getCategoryEntity().getId(): null)
		.categoryName(entity.getCategoryEntity()!=null?entity.getCategoryEntity().getName(): "N/A")
		.amount(entity.getAmount())
		.date(entity.getDate())
		.createdAt(entity.getCreatedAt())
		.updatedAt(entity.getUpdatedAt())
		.build();
		
	}
}
