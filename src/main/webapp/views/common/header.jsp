<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
    En-tête commun. A inclure au début du <body> de chaque page :
        <jsp:include page="/views/common/header.jsp"/>
    et mettre dans le <head> :
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
--%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<header class="topbar">
    <a class="topbar-app" href="${ctx}/dashboard">SecurityIncidentApp</a>
    <nav class="topbar-nav">
        <a href="${ctx}/dashboard">Tableau de bord</a>
        <a href="${ctx}/incidents">Incidents</a>
        <a href="${ctx}/logs">Logs</a>
        <c:if test="${sessionScope.user.admin}">
            <a href="${ctx}/rules">Règles</a>
            <a href="${ctx}/users">Utilisateurs</a>
        </c:if>
    </nav>
    <div class="topbar-user">
        <span><c:out value="${sessionScope.user.username}"/> (<c:out value="${sessionScope.user.role}"/>)</span>
        <a href="${ctx}/logout">Déconnexion</a>
    </div>
</header>
