<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Logs - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>Logs de connexion</h1>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>

    <form method="get" action="${ctx}/logs" class="card">
        <label for="type">Type</label>
        <select id="type" name="type">
            <option value="">Tous</option>
            <c:forEach var="t" items="${types}">
                <option value="${t}" <c:if test="${param.type == t.name()}">selected</c:if>>${t}</option>
            </c:forEach>
        </select>

        <label for="ip">Adresse IP</label>
        <input type="text" id="ip" name="ip" maxlength="45" value="<c:out value='${param.ip}'/>">

        <label for="debut">Du</label>
        <input type="date" id="debut" name="debut" value="<c:out value='${param.debut}'/>">

        <label for="fin">Au (inclus)</label>
        <input type="date" id="fin" name="fin" value="<c:out value='${param.fin}'/>">

        <p>
            <button type="submit" class="btn btn-primary">Filtrer</button>
            <a class="btn" href="${ctx}/logs">Réinitialiser</a>
        </p>
    </form>

    <table>
        <thead>
        <tr><th>Date</th><th>Type</th><th>Utilisateur saisi</th><th>Adresse IP</th><th>Description</th></tr>
        </thead>
        <tbody>
        <c:forEach var="log" items="${logs}">
            <tr>
                <td>${log.eventDateTexte}</td>
                <td>${log.eventType}</td>
                <td><c:out value="${log.username}"/></td>
                <td><c:out value="${log.ipAddress}"/></td>
                <td><c:out value="${log.description}"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty logs}">
            <tr><td colspan="5">Aucun log ne correspond aux filtres.</td></tr>
        </c:if>
        </tbody>
    </table>
    <p>Les 500 événements les plus récents au maximum sont affichés.</p>
</main>
</body>
</html>
