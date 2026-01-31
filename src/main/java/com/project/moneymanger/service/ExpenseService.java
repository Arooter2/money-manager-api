package com.project.moneymanger.service;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.project.moneymanger.dto.ExpenseDTO;
import com.project.moneymanger.entity.CategoryEntity;
import com.project.moneymanger.entity.ExpenseEntity;
import com.project.moneymanger.entity.ProfileEntity;
import com.project.moneymanger.repository.CategoryRepo;
import com.project.moneymanger.repository.ExpenseRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpenseService {
	
	private final CategoryRepo categoryRepo;
	
	private final ExpenseRepo expenseRepo;
	@Autowired
	private final ProfileService profileService;
	
	public ExpenseDTO addExpense(ExpenseDTO dto)
	{
			ProfileEntity profile = profileService.getCurrentProfile();	
	
				CategoryEntity category =categoryRepo.findById(dto.getCategoryId()).orElseThrow(()-> new RuntimeException("category not found"));
	
				ExpenseEntity newExpense = toEntity(dto,profile,category);
	
				newExpense=expenseRepo.save(newExpense);
				
				return toDTO(newExpense);
	}
	
	public List<ExpenseDTO> getCurrentMonthExpensesForCurrentUser()
	{
		ProfileEntity profile = profileService.getCurrentProfile();
		LocalDate now=LocalDate.now();
		LocalDate startDate=now.withDayOfMonth(1);
		LocalDate endDate=now.withDayOfMonth(now.lengthOfMonth());
		
		List<ExpenseEntity> list=expenseRepo.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate);
		return list.stream().map(this::toDTO).toList();
	}
	public void deleteExpense(Long expenseId)
	{
		ProfileEntity profile=profileService.getCurrentProfile();
		ExpenseEntity entity= expenseRepo.findById(expenseId).orElseThrow(()-> new RuntimeException("expense not found"));
		if(!entity.getProfile().getId().equals(profile.getId()))
		{
			throw new RuntimeException("unathorized delete the expense");
		}
		expenseRepo.delete(entity);
	}
	
	public List<ExpenseDTO> getLatest5ExpenseForCurrentUser()
	{
		ProfileEntity profile = profileService.getCurrentProfile();
List<ExpenseEntity>list=	expenseRepo.findTop5ByProfileIdOrderByDateDesc(profile.getId());	
	return list.stream().map(this::toDTO).toList();
	}
	
	public BigDecimal getTotalExpenseForCurrentUser() {
		
		ProfileEntity profile = profileService.getCurrentProfile();
		BigDecimal total	= expenseRepo.findTotalExpenseByProfileId(profile.getId());
		return total != null ? total : BigDecimal.ZERO;
		}
	
	//filter expense
	public List<ExpenseDTO> filterExpenses(LocalDate startDate,LocalDate endDate,String keyword,Sort sort)
	{
		ProfileEntity profile = profileService.getCurrentProfile();
		List<ExpenseEntity> list = expenseRepo.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase( profile.getId(),startDate, endDate, keyword,sort);
		return list.stream().map(this::toDTO).toList();
	}
	
	public List<ExpenseDTO> getExpenseForUserOnDate(Long profileId,LocalDate date)
	{
	
		List<ExpenseEntity> list=expenseRepo.findByProfileIdAndDate(profileId, date);
	return	list.stream().map(this::toDTO).toList();
	}
	private ExpenseEntity toEntity(ExpenseDTO dto,ProfileEntity profile,CategoryEntity category)
	{
		return ExpenseEntity.builder()
				.name(dto.getName())
				.icon(dto.getIcon())
				.amount(dto.getAmount())
				.date(dto.getDate())
			.profile(profile)
			.categoryEntity(category)
				.build();
	}
	
	private ExpenseDTO toDTO(ExpenseEntity entity)
	{
		return ExpenseDTO.builder()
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
