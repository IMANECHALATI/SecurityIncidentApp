<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%
    Integer code = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
    if (code == null) code = 500;
    String message;
    switch (code) {
        case 403: message = "Vous n'avez pas le droit d'accéder à cette page."; break;
        case 404: message = "La page demandée n'existe pas."; break;
        default:  message = "Une erreur est survenue. Réessayez ou contactez l'administrateur.";
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur <%= code %> - SecurityIncidentApp</title>
</head>
<body style="font-family: Arial, sans-serif; text-align: center; margin-top: 80px;">
    <h1>Erreur <%= code %></h1>
    <p><%= message %></p>
    <p><a href="<%= request.getContextPath() %>/">Retour à l'accueil</a></p>
</body>
</html>
