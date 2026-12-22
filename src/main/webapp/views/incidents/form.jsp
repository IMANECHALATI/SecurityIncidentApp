<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Incident - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>${empty incident.id ? "Nouvel incident" : "Modifier l'incident"}</h1>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${ctx}/incidents/save" class="card">
        <input type="hidden" name="id" value="${incident.id}">

        <label for="title">Titre</label>
        <input type="text" id="title" name="title" required maxlength="150"
               value="<c:out value='${incident.title}'/>">

        <label for="description">Description</label>
        <textarea id="description" name="description" rows="5" maxlength="5000"><c:out value="${incident.description}"/></textarea>

        <label for="severity">Gravité</label>
        <select id="severity" name="severity">
            <c:forEach var="g" items="${gravites}">
                <option value="${g}" <c:if test="${g == incident.severity}">selected</c:if>>${g}</option>
            </c:forEach>
        </select>

        <label for="ipAddress">Adresse IP (facultative)</label>
        <input type="text" id="ipAddress" name="ipAddress" maxlength="45"
               value="<c:out value='${incident.ipAddress}'/>">

        <label for="assignedUserId">Analyste affecté</label>
        <select id="assignedUserId" name="assignedUserId">
            <option value="">Personne</option>
            <c:forEach var="a" items="${analystes}">
                <option value="${a.id}" <c:if test="${a.id == incident.assignedUser.id}">selected</c:if>><c:out value="${a.username}"/></option>
            </c:forEach>
        </select>
        <p>Un incident OUVERT passe EN_COURS quand un analyste lui est affecté.</p>

        <p>
            <button type="submit" class="btn btn-primary">Enregistrer</button>
            <a class="btn" href="${ctx}/incidents">Annuler</a>
        </p>
    </form>
</main>
</body>
</html>
