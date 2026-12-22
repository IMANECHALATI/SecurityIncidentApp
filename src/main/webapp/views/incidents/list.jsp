<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Incidents - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>Incidents</h1>
    <p><a class="btn btn-primary" href="${ctx}/incidents/new">Nouvel incident</a></p>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>

    <form method="get" action="${ctx}/incidents" class="card">
        <label for="motCle">Recherche (titre, description ou adresse IP)</label>
        <input type="text" id="motCle" name="motCle" maxlength="150" value="<c:out value='${param.motCle}'/>">

        <label for="gravite">Gravité</label>
        <select id="gravite" name="gravite">
            <option value="">Toutes</option>
            <c:forEach var="g" items="${gravites}">
                <option value="${g}" <c:if test="${param.gravite == g.name()}">selected</c:if>>${g}</option>
            </c:forEach>
        </select>

        <label for="statut">Statut</label>
        <select id="statut" name="statut">
            <option value="">Tous</option>
            <c:forEach var="s" items="${statuts}">
                <option value="${s}" <c:if test="${param.statut == s.name()}">selected</c:if>>${s}</option>
            </c:forEach>
        </select>

        <p>
            <button type="submit" class="btn btn-primary">Filtrer</button>
            <a class="btn" href="${ctx}/incidents">Réinitialiser</a>
        </p>
    </form>

    <table>
        <thead>
        <tr><th>N°</th><th>Titre</th><th>Gravité</th><th>Statut</th><th>Adresse IP</th><th>Créé le</th><th>Affecté à</th></tr>
        </thead>
        <tbody>
        <c:forEach var="incident" items="${incidents}">
            <tr>
                <td>${incident.id}</td>
                <td><a href="${ctx}/incidents/detail?id=${incident.id}"><c:out value="${incident.title}"/></a></td>
                <td><span class="badge badge-${incident.severity}">${incident.severity}</span></td>
                <td><span class="badge badge-${incident.status}">${incident.status}</span></td>
                <td><c:out value="${incident.ipAddress}" default="-"/></td>
                <td>${incident.createdAtTexte}</td>
                <td><c:out value="${incident.assignedUser.username}" default="-"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty incidents}">
            <tr><td colspan="7">Aucun incident ne correspond aux filtres.</td></tr>
        </c:if>
        </tbody>
    </table>
</main>
</body>
</html>
