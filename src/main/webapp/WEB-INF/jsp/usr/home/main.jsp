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

			<%-- 넓은 화면은 좌(긴급)·우(미해결), 좁은 화면은 세로로 쌓임 --%>
			<div class="mt-8 grid grid-cols-1 lg:grid-cols-2 gap-8">
				<%-- min-w-0: 그리드 칸이 긴 제목에 밀려 넓어지지 않게 --%>
				<div class="min-w-0">
					<h2 class="text-xl font-bold">긴급</h2>
					<table class="table mt-2">
						<thead>
							<tr>
								<th>제목</th>
								<th class="whitespace-nowrap">설정자</th>
								<th class="whitespace-nowrap">설정 시간</th>
							</tr>
						</thead>
						<tbody>
							<c:forEach var="article" items="${urgentArticles }">
								<tr class="hover">
									<%-- max-w-0 + w-full: 제목 칸이 남은 폭을 차지하고, 넘치면 말줄임 --%>
									<td class="max-w-0 w-full"><a class="block truncate hover:underline" href="/usr/article/detail?id=${article.id }" title="${fn:escapeXml(article.title) }">${fn:escapeXml(article.title) }</a></td>
									<td class="whitespace-nowrap">${empty article.urgentMemberName ? '-' : fn:escapeXml(article.urgentMemberName) }</td>
									<td class="whitespace-nowrap">${article.urgentDate.substring(2, 16) }</td>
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

				<div class="min-w-0">
					<h2 class="text-xl font-bold">미해결</h2>
					<table class="table mt-2">
						<thead>
							<tr>
								<th>제목</th>
								<th class="whitespace-nowrap">경과일</th>
								<th class="whitespace-nowrap">상태</th>
								<th class="whitespace-nowrap">현장</th>
							</tr>
						</thead>
						<tbody>
							<c:forEach var="article" items="${unresolvedArticles }">
								<tr class="hover">
									<td class="max-w-0 w-full"><a class="block truncate hover:underline" href="/usr/article/detail?id=${article.id }" title="${fn:escapeXml(article.title) }">${fn:escapeXml(article.title) }</a></td>
									<td class="whitespace-nowrap">D+${article.elapsedDays }</td>
									<td class="whitespace-nowrap">${fn:escapeXml(article.status) }</td>
									<td class="whitespace-nowrap">${empty article.boardName ? '-' : fn:escapeXml(article.boardName) }</td>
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

		</div>
	</section>

<%@ include file="../common/footer.jsp" %>
