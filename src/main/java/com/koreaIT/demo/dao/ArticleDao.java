package com.koreaIT.demo.dao;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.koreaIT.demo.vo.Article;

@Mapper
public interface ArticleDao {
	
	@Insert("""
			INSERT INTO article
				SET regDate = NOW()
					, updateDate = NOW()
					, memberId = #{memberId}
					, boardId = #{boardId}
					, title = #{title}
					, `body` = #{body}
					, equipment = #{equipment}
					, workStage = #{workStage}
					, causeType = #{causeType}
					, `status` = #{status}
			""")
	public void writeArticle(int memberId, String title, String body, int boardId, String equipment, String workStage, String causeType, String status);

	@Select("""
			SELECT *
			    FROM article
			    WHERE id = #{id}
			""")
	public Article getArticleById(int id);

	@Update("""
			<script>
				UPDATE article
					SET updateDate = NOW()
						<if test="title != null and title !=''">
							, title = #{title}
						</if>
						<if test = "body != null and body != ''">
							, `body` = #{body}
						</if>
						<if test="equipment != null">
							, equipment = #{equipment}
						</if>
						<if test="workStage != null">
							, workStage = #{workStage}
						</if>
						<if test="causeType != null">
							, causeType = #{causeType}
						</if>
						<if test="status != null">
							, status = #{status}
						</if>
					WHERE id = #{id}
			</script>
			""")
	public void modifyArticle(int id, String title, String body, String equipment, String workStage, String causeType, String status);

	@Delete("""
			DELETE FROM article
				WHERE id = #{id}
			""")
	public void deleteArticle(int id);

	@Select("""
			<script>
			SELECT A.*
					, M.nickname AS writerName
					, IFNULL(SUM(R.point), 0) AS `point`
			    FROM article AS A
			    INNER JOIN `member` AS M
			    ON A.memberId = M.id
			    LEFT JOIN recommendPoint AS R
			    ON R.relTypeCode = 'article'
			    AND A.id = R.relId
			    WHERE A.boardId = #{boardId}
			    <if test="searchKeyword != ''">
			    	<choose>
			    		<when test="searchKeywordType == 'title'">
			    			AND A.title LIKE CONCAT('%', #{searchKeyword}, '%')
			    		</when>
			    		<when test="searchKeywordType == 'body'">
			    			AND A.body LIKE CONCAT('%', #{searchKeyword}, '%')
			    		</when>
			    		<otherwise>
			    			AND (
			    				title LIKE CONCAT('%', #{searchKeyword}, '%')
			    				OR A.body LIKE CONCAT('%', #{searchKeyword}, '%')
			    			)
			    		</otherwise>
			    	</choose>
			    </if>
			    <if test="searchStatus != ''">
			    	AND A.`status` = #{searchStatus}
			    </if>
			    <if test="searchCauseType != ''">
			    	AND A.causeType = #{searchCauseType}
			    </if>
			    GROUP BY A.id
			    ORDER BY id DESC
			    LIMIT #{limitStart}, #{itemsInAPage}
		    </script>
			""")
	public List<Article> getArticles(int boardId, String searchKeywordType, String searchKeyword, String searchStatus, String searchCauseType, int limitStart, int itemsInAPage);

	@Select("""
			SELECT LAST_INSERT_ID()
			""")
	public int getLastInsertId();

	@Select("""
			SELECT A.*
					, M.nickname AS writerName
					, RM.nickname AS resolverName
					, WM.nickname AS workerName
					, IFNULL(SUM(R.point), 0) AS `point`
				FROM article AS A
				INNER JOIN `member` AS M
				ON A.memberId = M.id
				LEFT JOIN `member` AS RM
				ON A.resolverId = RM.id
				LEFT JOIN `member` AS WM
				ON A.workerId = WM.id
				LEFT JOIN recommendPoint AS R
				ON R.relTypeCode = 'article'
				AND A.id = R.relId
				WHERE A.id = #{id}
				GROUP BY A.id
			""")
	public Article forPrintArticle(int id);

	@Select("""
			<script>
			SELECT COUNT(*)
				FROM article	
				WHERE boardId = #{boardId}
				<if test="searchKeyword != ''">
					<choose>
						<when test="searchKeywordType == 'title'">
							AND title LIKE CONCAT('%', #{searchKeyword}, '%' )
						</when>
						<when test="searchKeywordType == 'body'">
							AND `body` LIKE CONCAT('%', #{searchKeyword}, '%')
						</when>
						<otherwise>
							AND (
								title LIKE CONCAT('%', #{searchKeyword}, '%')
								OR `body` LIKE CONCAT('%', #{searchKeyword}, '%')
								
							)
						</otherwise>
					</choose>
				</if>
				<if test="searchStatus != ''">
					AND `status` = #{searchStatus}
				</if>
				<if test="searchCauseType != ''">
					AND causeType = #{searchCauseType}
				</if>
				
			</script>
			""")
	public int getArticlesCnt(int boardId, String searchKeywordType, String searchKeyword, String searchStatus, String searchCauseType);

	
	@Update("""
			UPDATE article
				SET hitCnt = hitCnt + 1
				WHERE id = #{id}
			""")
	public void increaseHitCnt(int id);

	@Update("""
			UPDATE article
				SET updateDate = NOW()
					, status = '해결'
					, resolverId = #{resolverId}
					, workerId = #{workerId}
					, resolveMemo = #{resolveMemo}
					, urgent = 0
					, urgentmemberId = NULL
					, urgentDate = NULL
				WHERE id = #{id}
			""")
	public void resolveArticle(int id, int resolverId, int workerId, String resolveMemo);
	
	@Update("""
			UPDATE article
				SET updateDate = NOW()
					, status = '진행 중'
					, resolverId = NULL
				WHERE id = #{id}
			""")
	public void reopenArticle(int id);

	// 긴급 설정. 해결된 글이면 재발로 보고 reopenArticle처럼 '진행 중' + 해결자 비움. (한 문장이라 상태 변경까지 함께 반영된다)
	// resolverId는 status보다 먼저 둔다. SET은 왼쪽부터 적용되므로, status를 먼저 바꾸면 resolverId의 IF 조건이 바뀐 값을 보고 해결자를 지우지 못한다.
	@Update("""
			UPDATE article
				SET updateDate = NOW()
					, urgent = 1
					, urgentmemberId = #{memberId}
					, urgentDate = NOW()
					, resolverId = IF(status = '해결', NULL, resolverId)
					, status = IF(status = '해결', '진행 중', status)
				WHERE id = #{id}
			""")
	public void setUrgent(int id, int memberId);

	@Update("""
			UPDATE article
				SET updateDate = NOW()
					, urgent = 0
					, urgentmemberId = NULL
					, urgentDate = NULL
				WHERE id = #{id}
			""")
	public void unsetUrgent(int id);

	// 메인 대시보드: 해결되지 않은 긴급 글, 긴급 설정 최신순
	@Select("""
			SELECT A.*
					, UM.nickname AS urgentMemberName
				FROM article AS A
				LEFT JOIN `member` AS UM
				ON A.urgentmemberId = UM.id
				WHERE A.urgent = 1
				AND A.`status` != '해결'
				ORDER BY A.urgentDate DESC
				LIMIT 10
			""")
	public List<Article> getUrgentArticles();

	// 메인 대시보드: 미해결 글, 오래된 순 (경과일 = 오늘 - 작성일)
	@Select("""
			SELECT A.*
					, B.name AS boardName
					, DATEDIFF(NOW(), A.regDate) AS elapsedDays
				FROM article AS A
				LEFT JOIN board AS B
				ON A.boardId = B.id
				WHERE A.`status` != '해결'
				ORDER BY A.regDate ASC
				LIMIT 10
			""")
	public List<Article> getUnresolvedArticles();
}