package com.koreaIT.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.koreaIT.demo.service.ArticleService;
import com.koreaIT.demo.service.ReplyService;
import com.koreaIT.demo.util.Util;
import com.koreaIT.demo.vo.Reply;
import com.koreaIT.demo.vo.ResultData;
import com.koreaIT.demo.vo.Rq;

@Controller
public class UsrReplyController {

	private ReplyService replyService;
	private ArticleService articleService;
	private Rq rq;
	
	public UsrReplyController(ReplyService replyService, ArticleService articleService, Rq rq) {
		this.replyService = replyService;
		this.articleService = articleService;
		this.rq = rq;
	}
	
	
	@PostMapping("/usr/replies")
	@ResponseBody
	public ResultData<Reply> doWriteAjax(String relTypeCode, int relId, String body) {

		if(Util.empty(body) || body.trim().length() < 2) {
			return ResultData.from("F-1", "내용을 2글자 이상 입력해주세요.");
		}
		
		if(!"article".equals(relTypeCode)) {
			return ResultData.from("F-2", "올바르지 않은 요청입니다.");
		}
		
		if(articleService.getArticleById(relId) == null) {
			return ResultData.from("F-3", Util.f("%d번 게시글은 존재하지 않습니다.", relId));
		}
		
		int id = replyService.writeReply(rq.getLoginedMemberId(), relTypeCode, relId, body);

		return ResultData.from("S-1", "댓글을 작성하셨습니다.", replyService.forPrintReply(id));
	}
	
	@GetMapping("/usr/replies/{id}")
	@ResponseBody
	public ResultData<Reply> getReplyContent(@PathVariable int id) {
		
		Reply reply = replyService.forPrintReply(id);
				
		if(reply == null) {
			return ResultData.from("F-1", Util.f("%d번 댓글은 존재하지 않습니다.", id));
		}
		
		return ResultData.from("S-1", "댓글 정보 조회 성공", reply);
		
	}
	
	@PutMapping("/usr/replies/{id}")
	@ResponseBody
	public ResultData<Reply> doModifyAjax(@PathVariable int id, String body) {
		
		if(Util.empty(body) || body.trim().length() < 2) {
			return ResultData.from("F-1", "내용을 2글자 이상 입력해주세요.");
		}
		
		Reply reply = replyService.getReplyById(id);
		
		if(reply == null) {
			return ResultData.from("F-2", Util.f("%d번 댓글은 존재하지 않습니다.", id));
		}
		
		if(rq.getLoginedMemberId() != reply.getMemberId()) {
			return ResultData.from("F-3", "해당 댓글에 대한 권한이 없습니다.");
		}
		
		replyService.modifyReply(id, body);
		
		return ResultData.from("S-1", "댓글을 수정 하셨습니다.", replyService.forPrintReply(id));
	}
	
	@DeleteMapping("/usr/replies/{id}")
	@ResponseBody
	public ResultData<Reply> doDeleteAjax(@PathVariable int id) {
		
		Reply reply = replyService.getReplyById(id);
		
		if(reply == null) {
			return ResultData.from("F-1", Util.f("%d번 댓글은 존재하지 않습니다.", id));
		}
		
		if(rq.getLoginedMemberId() != reply.getMemberId()) {
			return ResultData.from("F-2", "해당 댓글에 대한 권한이 없습니다.");
		}
		
		replyService.deleteReply(id);
		
		return ResultData.from("S-1", "댓글을 삭제했습니다.");
		
	}
}