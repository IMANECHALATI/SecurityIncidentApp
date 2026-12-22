<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Règles de détection - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>Règles de détection</h1>
    <p><a class="btn btn-primary" href="${ctx}/rules/new">Nouvelle règle</a></p>

    <table>
        <thead>
        <tr><th>Nom</th><th>Description</th><th>Seuil</th><th>Période</th><th>Gravité</th><th>Etat</th><th>Actions</th></tr>
        </thead>
        <tbody>
        <c:forEach var="rule" items="${rules}">
            <tr>
                <td><c:out value="${rule.name}"/></td>
                <td><c:out value="${rule.description}"/></td>
                <td>${rule.threshold} échecs</td>
                <td>${rule.timeWindowMinutes} min</td>
                <td><span class="badge badge-${rule.severity}">${rule.severity}</span></td>
                <td>${rule.active ? "Active" : "Inactive"}</td>
                <td>
                    <a class="btn" href="${ctx}/rules/edit?id=${rule.id}">Modifier</a>
                    <form method="post" action="${ctx}/rules/toggle" style="display:inline">
                        <input type="hidden" name="id" value="${rule.id}">
                        <button type="submit" class="btn">${rule.active ? "Désactiver" : "Activer"}</button>
                    </form>
                    <form method="post" action="${ctx}/rules/delete" style="display:inline"
                          onsubmit="return confirm('Supprimer cette règle ?');">
                        <input type="hidden" name="id" value="${rule.id}">
                        <button type="submit" class="btn btn-danger">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty rules}">
            <tr><td colspan="7">Aucune règle.</td></tr>
        </c:if>
        </tbody>
    </table>
</main>
</body>
</html>
