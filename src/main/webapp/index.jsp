<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Page d'accueil : renvoie vers la connexion (LoginServlet, étape 2) --%>
<% response.sendRedirect(request.getContextPath() + "/login"); %>
