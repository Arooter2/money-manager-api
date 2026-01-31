package com.project.moneymanger.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.project.moneymanger.entity.ProfileEntity;

import com.project.moneymanger.repository.profileRepo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

	private final profileRepo profileRepo;
	private final EmailService emailService;
	private final ExpenseService expenseService;
	
	@Value("${money.manager.frontend.url}")
	private String frontendUrl;
	
	
	@Scheduled(cron = "0 0 22 * * *",zone = "IST")
	public void sendDailyIncomeExpenseReminder()
	{
		log.info("job started: sendDailyIncomeExpenseReminder()");
	List<ProfileEntity> profiles = profileRepo.findAll();
	for(ProfileEntity profile:profiles)
	{
		String body="Hi"+profile.getFullName()+",<br><br>"+
	"this is a friendly reminder to add your income and expense for today in moneymanager"
				+"<a href="+ frontendUrl +"style='display:inline-block;padding:10px 20px;background-color:#4CAF50;color:#fff;text-decoration:none;border-radius:5px;font-weight:bold;'>Go to money manager</a>"
				+"<br><br>Best regards ,<br>Money manager team";
		emailService.sendEmail(profile.getEmail(),"daily reminder:Add your daily income and expenses", body);
	}
	}
	public void sendDailyExpenseSummary()
	{
		log.info("job started : sendDailyExpenseSummary()");
		List<ProfileEntity> profiles = profileRepo.findAll();
		
	}
}
