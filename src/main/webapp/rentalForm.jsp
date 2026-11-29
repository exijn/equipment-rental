<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="대여 등록" />
<jsp:useBean id="now" class="java.util.Date" />
<fmt:formatDate value="${now}" pattern="yyyy-MM-dd" var="today" />
<%@ include file="header.jsp" %>
<%@ include file="nav.jsp" %>

<main class="container">
    <h1>기자재 대여 등록</h1>

    <div id="server-error" data-msg="${fn:escapeXml(errorMessage)}" hidden></div>

    <form class="form-box" method="post" action="${ctx}/rentalInsert">
        <label>
            이용자
            <select name="member_id" required>
                <option value="">이용자를 선택하세요</option>
                <c:forEach var="m" items="${memberList}">
                    <option value="${fn:escapeXml(m.memberId)}" ${m.memberId == memberId ? 'selected' : ''}>
                        <c:out value="${m.name}" />
                        <c:choose>
                            <c:when test="${m.memberType == '학생'}">(${m.cohort}기 / ${m.studentNo})</c:when>
                            <c:otherwise>(교직원)</c:otherwise>
                        </c:choose>
                    </option>
                </c:forEach>
            </select>
        </label>

        <label>
            기자재
            <select name="equip_id" required>
                <option value="">기자재를 선택하세요</option>
                <c:forEach var="e" items="${equipmentList}">
                    <option value="${fn:escapeXml(e.equipId)}" ${e.equipId == selectedEquipId ? 'selected' : ''}>
                        <c:out value="${e.equipId} ${e.equipName}" />
                    </option>
                </c:forEach>
            </select>
            <c:if test="${empty equipmentList}">
                <span class="hint">대여 가능한 기자재가 없습니다.</span>
            </c:if>
        </label>

        <label>
            반납 예정일
            <input type="date" name="due_date" value="${fn:escapeXml(dueDate)}" min="${today}" required>
            <span class="hint">대여일은 오늘(${today})로 자동 기록됩니다.</span>
        </label>

        <div class="form-actions">
            <button type="submit" class="btn">대여 등록</button>
            <a class="btn secondary" href="${ctx}/equipList">취소</a>
        </div>
    </form>
</main>

<script>
    (function () {
        var el = document.getElementById('server-error');
        if (el && el.dataset.msg) {
            alert(el.dataset.msg);
        }
    })();
</script>

<%@ include file="footer.jsp" %>
