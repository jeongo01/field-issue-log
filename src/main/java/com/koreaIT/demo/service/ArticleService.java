package com.koreaIT.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koreaIT.demo.dao.ArticleDao;
import com.koreaIT.demo.dao.MemberDao;
import com.koreaIT.demo.dao.RecommendPointDao;
import com.koreaIT.demo.dao.ReplyDao;
import com.koreaIT.demo.util.Util;
import com.koreaIT.demo.vo.Article;
import com.koreaIT.demo.vo.Member;
import com.koreaIT.demo.vo.ResultData;

@Service
public class ArticleService {

	// 글쓰기·수정에서 사용자가 고를 수 있는 상태. '해결'은 doResolve로만 바꾼다.
	public static final List<String> EDITABLE_STATUSES = List.of("진행 중", "협의 중", "보류");

	// 긴급 설정·해제를 할 수 있는 최소 직책 등급
	public static final int URGENT_MIN_POSITION = 40;

	private ArticleDao articleDao;
	private ReplyDao replyDao;
	private RecommendPointDao recommendPointDao;
	private MemberDao memberDao;

	public ArticleService(ArticleDao articleDao, ReplyDao replyDao, RecommendPointDao recommendPointDao, MemberDao memberDao) {
		this.articleDao = articleDao;
		this.replyDao = replyDao;
		this.recommendPointDao = recommendPointDao;
		this.memberDao = memberDao;
	}

	public void writeArticle(int memberId, String title, String body, int boardId, String equipment, String workStage, String causeType, String status) {
		articleDao.writeArticle(memberId, title, body, boardId, equipment, workStage, causeType, status);
	}

	public Article getArticleById(int id) {
		return articleDao.getArticleById(id);
	}

	public void modifyArticle(int id, String title, String body, String equipment, String workStage, String causeType, String status) {
		articleDao.modifyArticle(id, title, body, equipment, workStage, causeType, status);
	}

	@Transactional
	public void deleteArticle(int id) {
		replyDao.deleteReplies("article", id);
		recommendPointDao.deletePoints("article", id);
		articleDao.deleteArticle(id);
	}

	public List<Article> getArticles(int boardId, String searchKeywordType, String searchKeyword, String searchStatus, String searchCauseType, int limitStart, int itemsInAPage) {
		return articleDao.getArticles(boardId, searchKeywordType, searchKeyword, searchStatus, searchCauseType, limitStart, itemsInAPage);
	}
	
	public int getLastInsertId() {
		return articleDao.getLastInsertId();
	}

	public Article forPrintArticle(int id) {
		return articleDao.forPrintArticle(id);
	}

	public int getArticlesCnt(int boardId, String searchKeywordType, String searchKeyword, String searchStatus, String searchCauseType) {
		return articleDao.getArticlesCnt(boardId, searchKeywordType, searchKeyword, searchStatus, searchCauseType);
	}

	public void increaseHitCnt(int id) {
		articleDao.increaseHitCnt(id);
	}

	// resolverId는 컨트롤러가 세션의 로그인 회원 id로 넘긴다. workerId·resolveMemo는 요청 값이므로 여기서 검사한다.
	public ResultData<Void> resolveArticle(int id, int resolverId, int workerId, String resolveMemo) {
		Article article = articleDao.getArticleById(id);

		if(article == null) {
			return ResultData.from("F-1", Util.f("%d번 게시물은 존재하지 않습니다.", id));
		}

		if("해결".equals(article.getStatus())) {
			return ResultData.from("F-2", "이미 해결된 이슈입니다.");
		}

		if(Util.empty(resolveMemo)) {
			return ResultData.from("F-3", "해결 메모를 입력해주세요.");
		}

		Member worker = memberDao.getMemberById(workerId);

		if(worker == null || worker.getDelStatus() == 1) {
			return ResultData.from("F-4", "존재하지 않거나 탈퇴한 작업자입니다.");
		}

		articleDao.resolveArticle(id, resolverId, workerId, resolveMemo);
		return ResultData.from("S-1", "해결 처리되었습니다.");
	}

	public void reopenArticle(int id) {
		articleDao.reopenArticle(id);
	}

	// 긴급 여부는 클라이언트 값이 아니라 DB의 현재 상태로 판단한다. 응답 data는 바뀐 urgent 값(0/1).
	public ResultData<Integer> toggleUrgent(int id, int loginedMemberId) {
		Article article = articleDao.getArticleById(id);

		if(article == null) {
			return ResultData.from("F-1", Util.f("%d번 게시글은 존재하지 않습니다.", id));
		}

		// 직책은 세션이 아니라 DB에서 매번 조회한다. (직책이 바뀌어도 바로 반영)
		Member member = memberDao.getMemberById(loginedMemberId);

		if(member == null || member.getPosition() < URGENT_MIN_POSITION) {
			return ResultData.from("F-2", "권한이 없습니다.");
		}

		if(article.getUrgent() == 1) {
			articleDao.unsetUrgent(id);
			return ResultData.from("S-1", "긴급이 해제되었습니다.", 0);
		}

		articleDao.setUrgent(id, loginedMemberId);
		return ResultData.from("S-2", "긴급으로 설정되었습니다.", 1);
	}

	public List<Article> getUrgentArticles() {
		return articleDao.getUrgentArticles();
	}

	public List<Article> getUnresolvedArticles() {
		return articleDao.getUnresolvedArticles();
	}

}
