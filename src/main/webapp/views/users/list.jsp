<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Utilisateurs - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>Utilisateurs</h1>
    <p><a class="btn btn-primary" href="${ctx}/users/new">Nouvel utilisateur</a></p>

    <c:if test="${not empty error}">
        <p class="alert alert-error"><c:out value="${error}"/></p>
    </c:if>

    <table>
        <thead>
        <tr><th>Nom d'utilisateur</th><th>Email</th><th>Rôle</th><th>Etat</th><th>Actions</th></tr>
        </thead>
        <tbody>
        <c:forEach var="u" items="${users}">
            <tr>
                <td><c:out value="${u.username}"/></td>
                <td><c:out value="${u.email}"/></td>
                <td>${u.role}</td>
                <td>${u.actif ? "Actif" : "Désactivé"}</td>
                <td>
                    <a class="btn" href="${ctx}/users/edit?id=${u.id}">Modifier</a>
                    <c:if test="${u.id != sessionScope.user.id}">
                        <form method="post" action="${ctx}/users/delete" style="display:inline"
                              onsubmit="return confirm('Supprimer ce compte ?');">
                            <input type="hidden" name="id" value="${u.id}">
                            <button type="submit" class="btn btn-danger">Supprimer</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>
</body>
</html>
