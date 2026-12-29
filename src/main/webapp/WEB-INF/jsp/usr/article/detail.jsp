<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

	<c:set var="pageTitle" value="DETAIL"/>
	<c:set var="hidePageTitle" value="true"/>
		
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/toastUiEditorLib.jsp" %>

	<script>
		$(function() {
			getRecommendPoint();
			
			$('#recommendBtn').click(function() {
						
				$.ajax({
					url : "../recommendPoint/doRecommendPoint",
					method : "post",
					data : {
						"relTypeCode" : "article",
						"relId" : ${article.id }
					},
					dataType : "json",
					success : function(data){
						if (data.success == false) {
							alert(data.msg);
							return;
						}
						location.reload();
					},
					error : function(xhr, status, error){
						console.error("ERROR : " + status + " - " + error);
					}
				})
			})

			$('#urgentBtn').click(function() {

				let urgentBtn = $(this);
				urgentBtn.prop('disabled', true);

				$.ajax({
					url : "doToggleUrgent",
					method : "post",
					data : {
						"id" : ${article.id }
					},
					dataType : "json",
					success : function(data){
						if (data.success == false) {
							alert(data.msg);
							return;
						}

						// 해결된 글에 긴급을 걸면 서버에서 '진행 중'으로 바뀌므로 화면 전체를 다시 불러온다.
						if (${article.status == '해결'}) {
							location.reload();
							return;
						}

						$('#urgentBtn').text(data.data == 1 ? "긴급 해제" : "긴급 설정");
					},
					error : function(xhr, status, error){
						console.error("ERROR : " + status + " - " + error);
						alert("요청 처리 중 문제가 발생했습니다. 로그인 상태를 확인해 주세요.");
					},
					complete : function() {
						urgentBtn.prop('disabled', false);
					}
				})
			})
		})

		const getRecommendPoint = function(){
			$.ajax({
				url : "../recommendPoint/getRecommendPoint",
				method : "get",
				data : {
					"relTypeCode" : "article",
					"relId" : ${article.id }
				},
				dataType : "json",
				success : function(data){
					if (data.success) {
						$('#recommendBtn').addClass('btn-active');
					}
				},
				error : function(xhr, status, error){
					console.error("ERROR : " + status + " - " + error);
				}
			})
		}
	</script>

	<section class="mt-8 text-xl">
		<div class="container mx-auto px-3">
			
			<div class="mt-2">
				<button class="btn btn-outline btn-sm" onclick="history.back();">뒤로가기</button>
			</div>
			
			<div class="mt-3 flex justify-between items-end">
				<h1 class="text-2xl">
					<span class="mr-2 text-gray-400">${article.id }</span>${pageTitle }					
				</h1>				
				<div class="grid grid-cols-[auto_auto] gap-x-3 text-sm text-gray-400">
					<span>작성일</span><span>${article.regDate.substring(0, 16) }</span>
					<span>수정일</span><span>${article.updateDate.substring(0, 16) }</span>
				</div>
			</div>
			
			<div class="mt-2 p-2 rounded-lg flex justify-between items-center gap-4">
				<div class="text-xl font-bold break-all">
					<span class="text-sm opacity-60 mr-2">제목</span>${fn:escapeXml(article.title) }
				</div>
				<div class="shrink-0 text-gray-400">
					<span class="text-sm opacity-60 mr-2">작성자</span>${fn:escapeXml(article.writerName) }	
				</div>
			</div>
			
			<div class="mt-3 grid grid-cols-2 md:grid-cols-4 gap-3 text-sm">
				<div class="p-3 border border-gray-600 rounded-lg flex justify-center items-center gap-3">
					<div class="opacity-60">장비명:</div>
					<div>${empty article.equipment ? '-' : fn:escapeXml(article.equipment) }</div>
				</div>
				
				<div class="p-3 border border-gray-600 rounded-lg flex justify-center items-center gap-3">
					<div class="opacity-60">작업 단계:</div>
					<div>${empty article.workStage ? '-' : fn:escapeXml(article.workStage) }</div>
				</div>
				
				<div class="p-3 border border-gray-600 rounded-lg flex justify-center items-center gap-3">
					<div class="opacity-60">원인 구분:</div>
					<div>${fn:escapeXml(article.causeType) }</div>
				</div>
				
				<div class="p-3 border border-gray-600 rounded-lg flex justify-center items-center gap-3">
					<div class="opacity-60">상태:</div>
					<div>${fn:escapeXml(article.status) }</div>
					<c:if test="${article.status == '해결'}">
						<div class="text-xs opacity-60">(해결자: ${fn:escapeXml(article.resolverName) })</div>
					</c:if>
				</div>	
			</div>
			
			<div class="mt-3 p-4 border border-gray-600 rounded-lg min-h-[100px]">
				<div class="toast-ui-viewer">
					<textarea hidden>${fn:escapeXml(article.body)}</textarea>
				</div>
			</div>

			<%-- 해결 기록: 해결된 글이면 "해결 기록", 다시 열린 글에 기록이 남아 있으면 "이전 해결 기록" --%>
			<c:if test="${article.workerId != null or not empty article.resolveMemo }">
				<div class="mt-3 p-4 border border-gray-600 rounded-lg text-sm">
					<div class="font-bold">${article.status == '해결' ? '해결 기록' : '이전 해결 기록' }</div>
					<div class="mt-2 flex gap-3">
						<span class="opacity-60 shrink-0">작업자</span>
						<span>${empty article.workerName ? '-' : fn:escapeXml(article.workerName) }</span>
					</div>
					<div class="mt-1 flex gap-3">
						<span class="opacity-60 shrink-0">메모</span>
						<%-- whitespace-pre-wrap으로 줄바꿈 유지. 태그 사이에 공백이 들어가지 않게 한 줄로 쓴다. --%>
						<div class="whitespace-pre-wrap break-all">${empty article.resolveMemo ? '-' : fn:escapeXml(article.resolveMemo) }</div>
					</div>
				</div>
			</c:if>

			<div class="mt-3 flex justify-between items-center">
				<div class="flex items-center gap-6 text-sm">
					<span>조회수 ${article.hitCnt }</span>
					<span class="flex items-center gap-2">
						<c:if test="${rq.loginedMemberId == 0}">
							<span>좋아요</span>
						</c:if>
						
						<c:if test="${rq.loginedMemberId != 0}">
							<button id="recommendBtn" class="btn btn-outline btn-xs mr-8">좋아요</button>
						</c:if>
						<span>${article.point }개</span>
					</span>
				</div>
				<div class="flex gap-2">
					<c:if test="${rq.loginedMemberId != 0 }">
						<button id="urgentBtn" class="btn btn-error btn-sm">${article.urgent == 1 ? '긴급 해제' : '긴급 설정' }</button>
						<c:if test="${article.status != '해결'}">
							<%-- 바로 처리하지 않고 모달을 연다. 열 때마다 폼을 처음 값(이전 기록)으로 되돌린다. --%>
							<button type="button" class="btn btn-outline btn-success btn-sm" onclick="resolveModal_open();">해결 처리</button>
						</c:if>
						<c:if test="${article.status == '해결'}">
							<form class="inline" method="post" action="doReopen" onsubmit="return confirm('이슈 사항을 다시 여시겠습니까?');">
								<input type="hidden" name="id" value="${article.id}"/>
								<button class="btn btn-outline btn-sm">다시 열기</button>
							</form>
						</c:if>
					</c:if>
					
					<c:if test="${rq.loginedMemberId == article.memberId}">
						<div class="flex gap-2">
							<a class="btn btn-outline btn-sm" href="modify?id=${article.id }">게시글 수정</a>
							<form class="inline" method="post" action="doDelete" onsubmit="return confirm('삭제 하시겠습니까?');">
								<input type="hidden" name="id" value="${article.id }" />
								<button class="btn btn-outline btn-sm">삭제</button>
							</form>
						</div>
					</c:if>				
				</div>
			</div>

			<c:if test="${rq.loginedMemberId != 0 and article.status != '해결' }">
				<dialog id="resolveModal" class="modal">
					<div class="modal-box">
						<h3 class="text-lg font-bold">해결 처리</h3>
						<form id="resolveForm" class="mt-4" method="post" action="/usr/article/doResolve" onsubmit="return resolveForm_onSubmit(this);">
							<input type="hidden" name="id" value="${article.id }"/>

							<label class="form-control w-full">
								<div class="label"><span class="label-text">작업자</span></div>
								<select class="select select-bordered w-full" name="workerId" required>
									<option value="" disabled ${article.workerId == null ? 'selected' : '' }>작업자를 선택해주세요</option>
									<c:forEach var="member" items="${members }">
										<option value="${member.id }" ${member.id == article.workerId ? 'selected' : '' }>${fn:escapeXml(member.nickname) }</option>
									</c:forEach>
								</select>
							</label>

							<label class="form-control w-full mt-3">
								<div class="label"><span class="label-text">해결 메모</span></div>
								<%-- 태그 사이에 공백·줄바꿈이 들어가면 그대로 값이 되므로 한 줄로 쓴다. --%>
								<textarea class="textarea textarea-bordered w-full h-32" name="resolveMemo" required placeholder="조치 내용을 입력해주세요.">${fn:escapeXml(article.resolveMemo) }</textarea>
							</label>

							<div class="modal-action">
								<button type="button" class="btn btn-sm" onclick="document.getElementById('resolveModal').close();">취소</button>
								<button type="submit" class="btn btn-success btn-sm">저장</button>
							</div>
						</form>
					</div>
					<%-- 바깥 영역 클릭 시 닫기 --%>
					<form method="dialog" class="modal-backdrop"><button>close</button></form>
				</dialog>

				<script>
					const resolveModal_open = function() {
						document.getElementById('resolveForm').reset();
						document.getElementById('resolveModal').showModal();
					}

					// required는 공백만 입력한 경우를 막지 못하므로 한 번 더 검사한다. (서버에서도 검사함)
					const resolveForm_onSubmit = function(form) {
						if (form.resolveMemo.value.trim().length == 0) {
							alert('해결 메모를 입력해주세요.');
							form.resolveMemo.focus();
							return false;
						}

						$(form).find('button[type="submit"]').prop('disabled', true);
						return true;
					}
				</script>
			</c:if>

		</div>
	</section>

	<script>
		const replyForm_onSubmit = function(form) {
			form.body.value = form.body.value.trim();
			
			if (form.body.value.length < 2) {
				alert('2글자 이상 입력해주세요.');
				form.body.focus();
				return;
			}
			
			let submitBtn = $(form).find('button');
			submitBtn.prop('disabled', true);

			$.ajax({
				url : "../replies",
				method : "post",
				data : {
					"relTypeCode" : form.relTypeCode.value,
					"relId" : form.relId.value,
					"body" : form.body.value
				},
				dataType : "json",
				success : function(data) {
					if (data.success == false) {
						alert(data.msg);
						return;
					}

					replyAppend(data.data);
					form.body.value = '';
				},
				error : function(xhr, status, error) {
					console.error("ERROR : " + status + " - " + error);
					alert('댓글 작성에 실패했습니다. 로그인 상태를 확인 후 다시 시도해주세요.');
				},
				complete : function() {
					submitBtn.prop('disabled', false);
				}
			})
		}

		const replyAppend = function(reply) {
			let addHtml = `
				<div id="\${reply.id}" class="py-3 border-b border-gray-700 last:border-b-0">
					<div class="flex items-start gap-4">
						<div class="reply-writer w-28 shrink-0 truncate text-yellow-500"></div>
						<div class="reply-body flex-grow break-all"></div>
						<div class="reply-date shrink-0 pt-1 text-xs text-gray-400"></div>
						<div class="w-8 shrink-0">
							<div class="dropdown dropdown-end">
								<div tabindex="0" role="button" class="btn btn-circle btn-ghost btn-sm">
									<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" class="inline-block w-5 h-5 stroke-current"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h.01M12 12h.01M19 12h.01M6 12a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0z"></path></svg>
								</div>
								<ul tabindex="0" class="z-[1] p-2 shadow menu menu-sm dropdown-content bg-base-100 rounded-box w-24">
									<li><a onclick="replyModify_getForm(\${reply.id})">수정</a></li>
									<li><a onclick="replyDelete(\${reply.id})">삭제</a></li>
								</ul>
							</div>
						</div>
					</div>
				</div>
			`;

			let replyContent = $(addHtml);

			replyContent.find('.reply-writer').text(reply.writerName);
			replyContent.find('.reply-body').html(reply.forPrintBody);
			replyContent.find('.reply-date').text(reply.updateDate.substring(0, 16));

			$('#replyList').append(replyContent);
		}

		let originalForm = null;
		let originalId = null;
		
		const replyModify_getForm = function(replyId) {
			if(originalForm != null) {
				replyModify_cancle(originalId);
			}
			
			$.ajax({
				url : "../replies/" + replyId,
				method : "get",
				dataType : "json",
				success : function(data){ 
					
					let replyContent = $('#' + replyId);
					
					originalId = replyId;
					originalForm = replyContent.html();
					
					let addHtml = ` 
						<form onsubmit="replyModify_submit(this, \${replyId}); return false;">
							<div class="mt-4 border border-gray-500 rounded-lg p-4">
								<div class="mb-2 reply-modify-writer"></div>
								<textarea class="textarea textarea-bordered textarea-info w-full" name="body" placeholder="댓글을 작성해보세요."></textarea>
								<div class="flex justify-end">
									<button onclick="replyModify_cancle(\${replyId});" class="btn btn-outline btn-sm mr-2" type="button">취소</button>
									<button class="btn btn-outline btn-sm">수정</button>
								</div>
							</div>
						</form>
					`;
					
					replyContent.empty().html(addHtml);
					replyContent.find('.reply-modify-writer').text(data.data.writerName);
					replyContent.find('textarea[name="body"]').val(data.data.body);
				},
				error : function(xhr, status, error){
					console.error("ERROR : " + status + " - " + error);
				}
			})
		}
		
		const replyModify_cancle = function(replyId) {
			let replyContent = $('#' + replyId);				
			
			replyContent.html(originalForm); 

			originalId = null;			
			originalForm = null;
		}
		
		const replyDelete = function(replyId) {
			if(confirm('정말 삭제하시겠습니까?') == false) {
				return;
			}
			
			$.ajax({
				url : "../replies/" + replyId,
				method : "delete",
				dataType : "json",
				success : function(data) {
					if (data.success == false) {
						alert(data.msg);
						return;
					}
					$('#' + replyId).remove();
				},
				error : function(xhr, status, error) {
					console.error("ERROR : " + status + " - " + error);
				}
			})
		}
		
		const replyModify_submit = function(form, replyId) {
			form.body.value = form.body.value.trim();
			
			if(form.body.value.length < 2) {
				alert('2글자 이상 입력해주세요.');
				form.body.focus();
				return;
			}
			
			$.ajax ({
				url: "../replies/" + replyId,
				method: "put",
				data: {
					"body": form.body.value		
				},
				dataType: "json",
				success: function(data) {
					if(data.success == false) {
						alert(data.msg);
						return;
					}
					
					replyModify_cancle(replyId)
					
					let replyContent = $('#' + replyId);
					replyContent.find('.reply-body').html(data.data.forPrintBody);
					replyContent.find('.reply-date').text(data.data.updateDate.substring(0, 16));
				},
				error : function(xhr, status, error) {
					console.error("ERROR: " + status + " - " + error);
				}
			}) 
		}
	</script>
	
	<section class="my-8 text-base">
		<div class="container mx-auto px-3">
			<div class="mb-2 text-lg">댓글</div>
			<div id="replyList">
				<c:forEach var="reply" items="${replies }">
					<div id="${reply.id }" class="py-3 border-b border-gray-700 last:border-b-0">
						<div class="flex items-start gap-4">
							<div class="w-28 shrink-0 truncate text-yellow-500">${fn:escapeXml(reply.writerName) }</div>
							<div class="reply-body flex-grow break-all">${reply.getForPrintBody() }</div>
							<div class="reply-date shrink-0 pt-1 text-xs text-gray-400">${reply.updateDate.substring(0, 16) }</div>
							<div class="w-8 shrink-0">
								<c:if test="${rq.loginedMemberId == reply.memberId }">
									<div class="dropdown dropdown-end">
										<div tabindex="0" role="button" class="btn btn-circle btn-ghost btn-sm">
									    	<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" class="inline-block w-5 h-5 stroke-current"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h.01M12 12h.01M19 12h.01M6 12a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0z"></path></svg>
									    </div>
										<ul tabindex="0" class="z-[1] p-2 shadow menu menu-sm dropdown-content bg-base-100 rounded-box w-24">
											<li><a onclick="replyModify_getForm(${reply.id })">수정</a></li>
											<li><a onclick="replyDelete(${reply.id })">삭제</a></li>
										</ul>
									</div>
								</c:if>
							</div>	
						</div>
					</div>
				</c:forEach>
			</div>
			
			<c:if test="${rq.loginedMemberId != 0 }">
				<form onsubmit="replyForm_onSubmit(this); return false;">
					<input type="hidden" name="relTypeCode" value="article" />
					<input type="hidden" name="relId" value="${article.id }"/>
					<div class="mt-4 border border-gray-500 rounded-lg p-4" >
						<div class="mb-2">${fn:escapeXml(rq.loginedMemberNickname) }</div>
						<textarea class="textarea textarea-bordered textarea-info w-full" name="body" placeholder="댓글 작성하기"></textarea>
						<div class="flex justify-end"><button class="btn btn-outline btn-sm">작성</button></div>
					</div>
				</form>
			</c:if>
		</div>
	</section>
	
<%@ include file="../common/footer.jsp" %>