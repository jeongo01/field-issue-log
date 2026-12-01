package com.koreaIT.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koreaIT.demo.dao.ArticleDao;
import com.koreaIT.demo.dao.RecommendPointDao;
import com.koreaIT.demo.dao.ReplyDao;
import com.koreaIT.demo.vo.Article;

@Service
public class ArticleService {

	// 글쓰기·수정에서 사용자가 고를 수 있는 상태. '해결'은 doResolve로만 바꾼다.
	public static final List<String> EDITABLE_STATUSES = List.of("진행 중", "협의 중", "보류");

	private ArticleDao articleDao;
	private ReplyDao replyDao;
	private RecommendPointDao recommendPointDao;
	
	public ArticleService(ArticleDao articleDao, ReplyDao replyDao, RecommendPointDao recommendPointDao) {
		this.articleDao = articleDao;
		this.replyDao = replyDao;
		this.recommendPointDao = recommendPointDao;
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

	public void resolveArticle(int id, int resolverId) {
		articleDao.resolveArticle(id, resolverId);
	}

	public void reopenArticle(int id) {
		articleDao.reopenArticle(id);
	}

}
