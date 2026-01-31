package com.project.moneymanger.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class RecentTransactionDTO {

	private Long id;
	private String icon;
	private Long profileId;
	private String name;
	private BigDecimal amount;
	private LocalDate date;
	private LocalDateTime updatedAt;
	private LocalDateTime createdAt;
	private String type;
}
