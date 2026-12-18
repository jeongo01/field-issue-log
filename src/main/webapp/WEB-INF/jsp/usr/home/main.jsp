<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

	<c:set var="pageTitle" value="MAIN" />

<%@ include file="../common/header.jsp" %>
	<section class="mt-8">
		<div class="container mx-auto">
			<div class="flex">
				<div class="modal-exam"><span>모달예시</span></div>
				&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
				<div class="popUp-exam"><span>팝업예시</span></div>
			</div>

			<div class="layer-bg"></div>
			<div class="layer">
				<h1>MODAL</h1>
				<span class="close-btn-x">&times;</span>
				<div>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</div>
				<span class="close-btn btn btn-wide btn-outline btn-text-color">CLOSE</span>
			</div>

			<div class="mt-8">
				<h2 class="text-xl font-bold">긴급</h2>
				<table class="table mt-2">
					<thead>
						<tr>
							<th>제목</th>
							<th>설정자</th>
							<th>설정 시간</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="article" items="${urgentArticles }">
							<tr class="hover">
								<td class="hover:underline"><a href="/usr/article/detail?id=${article.id }">${fn:escapeXml(article.title) }</a></td>
								<td>${empty article.urgentMemberName ? '-' : fn:escapeXml(article.urgentMemberName) }</td>
								<td>${article.urgentDate.substring(2, 16) }</td>
							</tr>
						</c:forEach>
						<c:if test="${empty urgentArticles }">
							<tr>
								<td colspan="3" class="text-center">해당 글이 없습니다.</td>
							</tr>
						</c:if>
					</tbody>
				</table>
			</div>

			<div class="mt-8">
				<h2 class="text-xl font-bold">미해결</h2>
				<table class="table mt-2">
					<thead>
						<tr>
							<th>제목</th>
							<th>경과일</th>
							<th>상태</th>
							<th>현장</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="article" items="${unresolvedArticles }">
							<tr class="hover">
								<td class="hover:underline"><a href="/usr/article/detail?id=${article.id }">${fn:escapeXml(article.title) }</a></td>
								<td>D+${article.elapsedDays }</td>
								<td>${fn:escapeXml(article.status) }</td>
								<td>${empty article.boardName ? '-' : fn:escapeXml(article.boardName) }</td>
							</tr>
						</c:forEach>
						<c:if test="${empty unresolvedArticles }">
							<tr>
								<td colspan="4" class="text-center">해당 글이 없습니다.</td>
							</tr>
						</c:if>
					</tbody>
				</table>
			</div>

		</div>
	</section>

<%@ include file="../common/footer.jsp" %>
