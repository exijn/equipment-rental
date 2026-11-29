<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="대여 현황" />
<%@ include file="header.jsp" %>
<%@ include file="nav.jsp" %>

<main class="container">
    <h1>대여 현황</h1>

    <c:if test="${not empty errorMessage}">
        <p class="alert"><c:out value="${errorMessage}" /></p>
    </c:if>

    <div class="summary">
        <div class="stat"><span>전체 대여</span><strong>${summary.totalRentals}</strong></div>
        <div class="stat"><span>미반납 (대여중·연체)</span><strong>${summary.activeRentals}</strong></div>
        <div class="stat"><span>연체</span><strong>${summary.overdueRentals}</strong></div>
        <div class="stat"><span>반납완료</span><strong>${summary.returnedRentals}</strong></div>
    </div>

    <form class="search-form" method="get" action="${ctx}/rentalList">
        <select name="rstatus">
            <option value="전체" ${empty rstatus or rstatus == '전체' ? 'selected' : ''}>상태: 전체</option>
            <option value="대여중" ${rstatus == '대여중' ? 'selected' : ''}>대여중</option>
            <option value="연체" ${rstatus == '연체' ? 'selected' : ''}>연체</option>
            <option value="반납완료" ${rstatus == '반납완료' ? 'selected' : ''}>반납완료</option>
        </select>
        <input type="text" name="name" value="${fn:escapeXml(name)}" placeholder="이용자명 검색">
        <button type="submit" class="btn">검색</button>
    </form>

    <c:choose>
        <c:when test="${empty rentalList}">
            <p class="empty">대여 내역이 없습니다.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>대여번호</th>
                            <th>이용자</th>
                            <th>기자재</th>
                            <th>대여일</th>
                            <th>반납예정일</th>
                            <th>실제반납일</th>
                            <th>상태</th>
                            <th>관리</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${rentalList}">
                            <tr>
                                <td>${r.rentalId}</td>
                                <td><c:out value="${r.memberName}" /></td>
                                <td><c:out value="${r.equipName}" /></td>
                                <td><fmt:formatDate value="${r.rentalDate}" pattern="yyyy-MM-dd" /></td>
                                <td><fmt:formatDate value="${r.dueDate}" pattern="yyyy-MM-dd" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty r.returnDate}">-</c:when>
                                        <c:otherwise><fmt:formatDate value="${r.returnDate}" pattern="yyyy-MM-dd" /></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <span class="badge ${r.rentalStatus == '연체' ? 'st-overdue' : r.rentalStatus == '반납완료' ? 'st-returned' : 'st-rented'}">
                                        <c:out value="${r.rentalStatus}" />
                                    </span>
                                </td>
                                <td>
                                    <c:if test="${empty r.returnDate}">
                                        <form class="inline" method="post" action="${ctx}/rentalReturn"
                                              onsubmit="return confirm('반납 처리하시겠습니까?');">
                                            <input type="hidden" name="rental_id" value="${r.rentalId}">
                                            <button type="submit" class="btn small">반납</button>
                                        </form>
                                    </c:if>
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
