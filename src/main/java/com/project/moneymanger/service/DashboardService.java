package com.project.moneymanger.service;

import java.util.LinkedHashMap;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.poi.ss.formula.eval.ConcatEval;
import org.hibernate.grammars.hql.HqlParser.ConcatenationExpressionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.moneymanger.dto.ExpenseDTO;
import com.project.moneymanger.dto.IncomeDTO;
import com.project.moneymanger.entity.ProfileEntity;
import com.project.moneymanger.dto.RecentTransactionDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {
	

	private final ExpenseService expenseService;

	private final IncomeService incomeService;
	
	private final ProfileService profileService;
	
	public Map<String, Object> getDashboardData()
	{
		ProfileEntity profile = profileService.getCurrentProfile();
		Map<String, Object> returnValue = new LinkedHashMap<>();
		List<IncomeDTO> latestIncome=incomeService.getLatest5IncomeForCurrentUser();
		List<ExpenseDTO> latestExpense= expenseService.getLatest5ExpenseForCurrentUser();
		List<RecentTransactionDTO> recentTransactionDTOs = Stream.concat(latestIncome.stream().map(income-> RecentTransactionDTO.builder()
				.id(income.getId())
				.profileId(profile.getId())
				.icon(income.getIcon())
				.name(income.getName())
				.amount(income.getAmount())
				.date(income.getDate())
				.createdAt(income.getCreatedAt())
				.updatedAt(income.getUpdatedAt())
				.type("income")
				.build()),
				latestExpense.stream().map(expense->
				RecentTransactionDTO.builder()
				.id(expense.getId())
				.profileId(profile.getId())
				.icon(expense.getIcon())
				.name(expense.getName())
				.amount(expense.getAmount())
				.date(expense.getDate())
				.createdAt(expense.getCreatedAt())
				.updatedAt(expense.getUpdatedAt())
				.type("expense")
				.build()))
				.sorted((a,b)->{
				int cmp = b.getDate().compareTo(a.getDate());
				if(cmp==0 && a.getCreatedAt() != null && b.getCreatedAt() !=null )
					{
					return b.getCreatedAt().compareTo(a.getCreatedAt());
					}
				return cmp;
					
				
				}).collect(Collectors.toList());
		returnValue.put("total balance",incomeService.getTotalIncomeForCurrentUser()
				.subtract(expenseService.getTotalExpenseForCurrentUser()));
		returnValue.put("totalIncome", incomeService.getTotalIncomeForCurrentUser());
		returnValue.put("total expense",expenseService.getTotalExpenseForCurrentUser());
		returnValue.put("recent5Expenses", latestExpense);
		returnValue.put("total5Incomes", latestIncome);
		returnValue.put("recentTransactions", recentTransactionDTOs);
		return returnValue;
	}
	

}
