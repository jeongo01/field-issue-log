package com.koreaIT.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.koreaIT.demo.service.ArticleService;
import com.koreaIT.demo.service.RecommendPointService;
import com.koreaIT.demo.util.Util;
import com.koreaIT.demo.vo.RecommendPoint;
import com.koreaIT.demo.vo.ResultData;
import com.koreaIT.demo.vo.Rq;

@Controller
public class UsrRecommendPointController {
	private RecommendPointService recommendPointService;
	private ArticleService articleService;
	private Rq rq;

	public UsrRecommendPointController(RecommendPointService recommendPointService, ArticleService articleService, Rq rq) {
		this.recommendPointService = recommendPointService;
		this.articleService = articleService;
		this.rq = rq;
	}
	
	@RequestMapping("/usr/recommendPoint/getRecommendPoint")
	@ResponseBody
	public ResultData<RecommendPoint> getRecommendPoint(String relTypeCode, int relId) {
		RecommendPoint recommendPoint = recommendPointService.getRecommendPoint(rq.getLoginedMemberId(), relTypeCode, relId);
		
		if(recommendPoint == null) {
			return ResultData.from("F-1", "기록 없음");
		}
		
		return ResultData.from("S-1", "좋아요 조회", recommendPoint);
	}
	
	@PostMapping("/usr/recommendPoint/doRecommendPoint")
	@ResponseBody
	public ResultData<String> doRecommendPoint(String relTypeCode, int relId) {

		if(!"article".equals(relTypeCode)) {
			return ResultData.from("F-1", "올바르지 않은 요청입니다.");
		}

		if(articleService.getArticleById(relId) == null) {
			return ResultData.from("F-2", Util.f("%d번 게시물은 존재하지 않습니다.", relId));
		}

		return recommendPointService.toggleRecommendPoint(rq.getLoginedMemberId(), relTypeCode, relId);
	}
}
