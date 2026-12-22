<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Détail d'un incident - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>Incident n° ${incident.id} : <c:out value="${incident.title}"/></h1>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>

    <table class="card">
        <tbody>
        <tr><th>Gravité</th><td><span class="badge badge-${incident.severity}">${incident.severity}</span></td></tr>
        <tr><th>Statut</th><td><span class="badge badge-${incident.status}">${incident.status}</span></td></tr>
        <tr><th>Description</th><td><c:out value="${incident.description}" default="-"/></td></tr>
        <tr><th>Adresse IP</th><td><c:out value="${incident.ipAddress}" default="-"/></td></tr>
        <tr><th>Origine</th>
            <td>
                <c:choose>
                    <c:when test="${not empty rule}">Règle « <c:out value="${rule.name}"/> »</c:when>
                    <c:otherwise>Saisie manuelle, ou règle supprimée</c:otherwise>
                </c:choose>
            </td></tr>
        <tr><th>Affecté à</th><td><c:out value="${incident.assignedUser.username}" default="-"/></td></tr>
        <tr><th>Créé le</th><td>${incident.createdAtTexte}</td></tr>
        <tr><th>Modifié le</th><td>${empty incident.updatedAt ? "-" : incident.updatedAtTexte}</td></tr>
        </tbody>
    </table>

    <c:choose>
        <c:when test="${incident.status == 'FERME'}">
            <p class="alert alert-info">Cet incident est fermé : son statut ne peut plus changer.</p>
        </c:when>
        <c:otherwise>
            <form method="post" action="${ctx}/incidents/status" class="card">
                <input type="hidden" name="id" value="${incident.id}">
                <label for="status">Nouveau statut</label>
                <select id="status" name="status">
                    <c:forEach var="s" items="${statuts}">
                        <option value="${s}" <c:if test="${s == incident.status}">selected</c:if>>${s}</option>
                    </c:forEach>
                </select>
                <p><button type="submit" class="btn btn-primary">Changer le statut</button></p>
            </form>
        </c:otherwise>
    </c:choose>

    <a class="btn" href="${ctx}/incidents">Retour à la liste</a>
    <a class="btn" href="${ctx}/incidents/edit?id=${incident.id}">Modifier</a>
    <c:if test="${sessionScope.user.admin}">
        <form method="post" action="${ctx}/incidents/delete" style="display:inline"
              onsubmit="return confirm('Supprimer cet incident ?');">
            <input type="hidden" name="id" value="${incident.id}">
            <button type="submit" class="btn btn-danger">Supprimer</button>
        </form>
    </c:if>
</main>
</body>
</html>
