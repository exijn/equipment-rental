<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="pageTitle" value="기자재 목록" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<%@ include file="header.jsp" %>
<%@ include file="nav.jsp" %>

<main class="container">
    <h1>기자재 목록</h1>

    <c:if test="${not empty errorMessage}">
        <p class="alert"><c:out value="${errorMessage}" /></p>
    </c:if>

    <form class="search-form" method="get" action="${ctx}/equipList">
        <input type="text" name="keyword" value="${fn:escapeXml(keyword)}" placeholder="기자재명 검색">
        <select name="category">
            <option value="전체" ${empty category or category == '전체' ? 'selected' : ''}>분류: 전체</option>
            <option value="전자기기" ${category == '전자기기' ? 'selected' : ''}>전자기기</option>
            <option value="촬영장비" ${category == '촬영장비' ? 'selected' : ''}>촬영장비</option>
            <option value="기타" ${category == '기타' ? 'selected' : ''}>기타</option>
        </select>
        <select name="status">
            <option value="전체" ${empty status or status == '전체' ? 'selected' : ''}>상태: 전체</option>
            <option value="대여가능" ${status == '대여가능' ? 'selected' : ''}>대여가능</option>
            <option value="대여중" ${status == '대여중' ? 'selected' : ''}>대여중</option>
            <option value="수리중" ${status == '수리중' ? 'selected' : ''}>수리중</option>
        </select>
        <button type="submit" class="btn">검색</button>
    </form>

    <div class="toolbar">
        <a class="btn" href="${ctx}/equipForm">기자재 등록</a>
    </div>

    <c:choose>
        <c:when test="${empty equipmentList}">
            <p class="empty">등록된 기자재가 없습니다.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>기자재번호</th>
                            <th>기자재명</th>
                            <th>분류</th>
                            <th>보관 위치</th>
                            <th>상태</th>
                            <th>관리</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="e" items="${equipmentList}">
                            <tr>
                                <td><c:out value="${e.equipId}" /></td>
                                <td><c:out value="${e.equipName}" /></td>
                                <td><c:out value="${empty e.category ? '-' : e.category}" /></td>
                                <td><c:out value="${empty e.location ? '-' : e.location}" /></td>
                                <td>
                                    <span class="badge ${e.status == '대여가능' ? 'st-available' : e.status == '대여중' ? 'st-rented' : 'st-repair'}">
                                        <c:out value="${e.status}" />
                                    </span>
                                </td>
                                <td>
                                    <div class="actions">
                                        <c:if test="${e.status == '대여가능'}">
                                            <a class="btn small" href="${ctx}/rentalForm?equip_id=${fn:escapeXml(e.equipId)}">대여</a>
                                        </c:if>
                                        <a class="btn small secondary" href="${ctx}/equipForm?equip_id=${fn:escapeXml(e.equipId)}">수정</a>
                                        <form class="inline" method="post" action="${ctx}/equipDelete"
                                              onsubmit="return confirm('이 기자재를 삭제하시겠습니까?');">
                                            <input type="hidden" name="equip_id" value="${fn:escapeXml(e.equipId)}">
                                            <button type="submit" class="btn small danger">삭제</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="footer.jsp" %>
