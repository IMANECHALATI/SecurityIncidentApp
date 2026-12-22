<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Règle de détection - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>${empty rule.id ? "Nouvelle règle" : "Modifier la règle"}</h1>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${ctx}/rules/save" class="card">
        <input type="hidden" name="id" value="${rule.id}">

        <label for="name">Nom</label>
        <input type="text" id="name" name="name" required maxlength="100" value="<c:out value='${rule.name}'/>">

        <label for="description">Description</label>
        <input type="text" id="description" name="description" maxlength="255"
               value="<c:out value='${rule.description}'/>">

        <label for="threshold">Seuil (nombre d'échecs)</label>
        <input type="number" id="threshold" name="threshold" min="1" required value="${rule.threshold}">

        <label for="timeWindowMinutes">Période (minutes)</label>
        <input type="number" id="timeWindowMinutes" name="timeWindowMinutes" min="1" required
               value="${rule.timeWindowMinutes}">

        <label for="severity">Gravité</label>
        <select id="severity" name="severity">
            <c:forEach var="g" items="${gravites}">
                <option value="${g}" <c:if test="${g == rule.severity}">selected</c:if>>${g}</option>
            </c:forEach>
        </select>

        <label><input type="checkbox" name="active" value="true" style="width:auto"
                      <c:if test="${rule.active}">checked</c:if>> Règle active</label>

        <p>
            <button type="submit" class="btn btn-primary">Enregistrer</button>
            <a class="btn" href="${ctx}/rules">Annuler</a>
        </p>
    </form>
</main>
</body>
</html>
