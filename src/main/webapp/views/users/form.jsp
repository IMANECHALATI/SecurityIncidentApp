<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Utilisateur - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>${empty compte.id ? "Nouvel utilisateur" : "Modifier l'utilisateur"}</h1>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${ctx}/users/save" class="card">
        <input type="hidden" name="id" value="${compte.id}">

        <label for="username">Nom d'utilisateur</label>
        <input type="text" id="username" name="username" required maxlength="50" autocomplete="off"
               value="<c:out value='${compte.username}'/>">

        <label for="email">Email</label>
        <input type="email" id="email" name="email" required maxlength="100"
               value="<c:out value='${compte.email}'/>">

        <label for="password">Mot de passe (8 caractères minimum)</label>
        <input type="password" id="password" name="password" minlength="8" autocomplete="new-password"
               <c:if test="${empty compte.id}">required</c:if>>
        <c:if test="${not empty compte.id}">
            <p>Laisser vide pour garder le mot de passe actuel.</p>
        </c:if>

        <label for="role">Rôle</label>
        <select id="role" name="role">
            <c:forEach var="r" items="${roles}">
                <option value="${r}" <c:if test="${r == compte.role}">selected</c:if>>${r}</option>
            </c:forEach>
        </select>

        <label><input type="checkbox" name="actif" value="true" style="width:auto"
                      <c:if test="${compte.actif}">checked</c:if>> Compte actif</label>

        <p>
            <button type="submit" class="btn btn-primary">Enregistrer</button>
            <a class="btn" href="${ctx}/users">Annuler</a>
        </p>
    </form>
</main>
</body>
</html>
