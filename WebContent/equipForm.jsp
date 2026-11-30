<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isUpdate" value="${mode == 'update'}" />
<c:set var="pageTitle" value="${isUpdate ? '기자재 수정' : '기자재 등록'}" />
<%@ include file="header.jsp" %>
<%@ include file="nav.jsp" %>

<main class="container">
    <h1>${isUpdate ? '기자재 수정' : '기자재 등록'}</h1>

    <%-- 서버 검증 실패 시 EquipmentServlet이 errorMessage를 넣어 이 화면으로 되돌아온다 --%>
    <div id="server-error" data-msg="${fn:escapeXml(errorMessage)}" hidden></div>

    <form class="form-box" method="post" action="${ctx}/${isUpdate ? 'equipUpdate' : 'equipInsert'}">
        <input type="hidden" name="mode" value="${mode}">

        <label>
            기자재번호
            <input type="text" name="equip_id" value="${fn:escapeXml(equipment.equipId)}"
                   pattern="[A-Z]{2}-[0-9]{3}" placeholder="NB-004" required ${isUpdate ? 'readonly' : ''}>
            <span class="hint">영문 대문자 2자리-숫자 3자리 (예: NB-004). 등록 후 변경할 수 없습니다.</span>
        </label>

        <label>
            기자재명
            <input type="text" name="equip_name" value="${fn:escapeXml(equipment.equipName)}"
                   maxlength="50" required>
        </label>

        <label>
            분류
            <select name="category">
                <option value="" ${empty equipment.category ? 'selected' : ''}>선택 안 함</option>
                <option value="전자기기" ${equipment.category == '전자기기' ? 'selected' : ''}>전자기기</option>
                <option value="촬영장비" ${equipment.category == '촬영장비' ? 'selected' : ''}>촬영장비</option>
                <option value="기타" ${equipment.category == '기타' ? 'selected' : ''}>기타</option>
            </select>
        </label>

        <label>
            보관 위치
            <input type="text" name="location" value="${fn:escapeXml(equipment.location)}" maxlength="30">
        </label>

        <c:choose>
            <c:when test="${!isUpdate}">
                <%-- 등록 시 상태는 서버에서 '대여가능'으로 고정된다 --%>
                <p class="hint">상태: 대여가능 (등록 시 자동 설정)</p>
            </c:when>
            <c:when test="${equipment.status == '대여중'}">
                <%-- 대여 중인 기자재는 상태를 직접 바꿀 수 없다 (대여·반납 처리로만 변경) --%>
                <input type="hidden" name="status" value="대여중">
                <p class="hint">상태: 대여중 (반납 처리 후 변경 가능)</p>
            </c:when>
            <c:otherwise>
                <label>
                    상태
                    <select name="status">
                        <option value="대여가능" ${equipment.status == '대여가능' ? 'selected' : ''}>대여가능</option>
                        <option value="수리중" ${equipment.status == '수리중' ? 'selected' : ''}>수리중</option>
                    </select>
                </label>
            </c:otherwise>
        </c:choose>

        <div class="form-actions">
            <button type="submit" class="btn">저장</button>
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
