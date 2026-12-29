package com.koreaIT.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Article {
	private int id;
	private String regDate;
	private String updateDate;
	private int memberId;
	private String title;
	private String body;
	private int hitCnt;
	private int point;
	private int boardId;
	
	private String writerName;
	
	private String equipment;
	private String workStage;
	private String causeType;
	private String status;
	private Integer resolverId;
	private String resolverName;
	
	private int urgent;
	private Integer urgentmemberId;
	private String urgentDate;
	private String urgentMemberName;

	private String boardName;
	private int elapsedDays;
	
	private Integer workerId;
	private String workerName;
	private String resolveMemo;
}