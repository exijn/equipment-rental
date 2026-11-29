<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="홈" />
<%@ include file="header.jsp" %>
<%@ include file="nav.jsp" %>

<main class="container">
    <h1>전체 현황</h1>

    <h2 style="font-size:16px">기자재</h2>
    <div class="summary">
        <div class="stat"><span>전체 기자재</span><strong>${summary.totalEquipment}</strong></div>
        <div class="stat"><span>대여가능</span><strong>${summary.availableEquipment}</strong></div>
        <div class="stat"><span>대여중</span><strong>${summary.rentedEquipment}</strong></div>
        <div class="stat"><span>수리중</span><strong>${summary.repairingEquipment}</strong></div>
    </div>

    <h2 style="font-size:16px">대여</h2>
    <div class="summary">
        <div class="stat"><span>전체 대여 내역</span><strong>${summary.totalRentals}</strong></div>
        <div class="stat"><span>미반납 (대여중·연체)</span><strong>${summary.activeRentals}</strong></div>
        <div class="stat"><span>연체</span><strong>${summary.overdueRentals}</strong></div>
        <div class="stat"><span>반납완료</span><strong>${summary.returnedRentals}</strong></div>
    </div>
</main>

<%@ include file="footer.jsp" %>
