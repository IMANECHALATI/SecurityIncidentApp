<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="login-page">
<main class="login-box">
    <p class="login-app">SecurityIncidentApp</p>
    <h1>Connexion</h1>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>
    <c:if test="${param.logout != null}">
        <p class="alert alert-info">Vous êtes déconnecté.</p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="username">Nom d'utilisateur</label>
        <input type="text" id="username" name="username" value="<c:out value='${username}'/>"
               required autofocus autocomplete="username" maxlength="50">

        <label for="password">Mot de passe</label>
        <input type="password" id="password" name="password" required autocomplete="current-password">

        <button type="submit" class="btn btn-primary btn-block">Se connecter</button>
    </form>
</main>
</body>
</html>
