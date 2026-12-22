<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tableau de bord - SecurityIncidentApp</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<jsp:include page="/views/common/header.jsp"/>
<main class="container">
    <h1>Tableau de bord</h1>

    <div class="stats">
        <div class="card"><p>Total des incidents</p><strong>${total}</strong></div>
        <div class="card"><p>Critiques</p><strong>${critiques}</strong></div>
        <div class="card"><p>Ouverts</p><strong>${ouverts}</strong></div>
        <div class="card"><p>Résolus</p><strong>${resolus}</strong></div>
    </div>

    <%-- dashboard.js lit les attributs data-labels et data-valeurs de chaque graphique --%>
    <div class="charts">
        <div class="card">
            <h2>Incidents par gravité</h2>
            <div class="chart-zone">
                <canvas class="graphique" role="img" aria-label="Nombre d'incidents par gravité"
                        data-labels="<c:forEach var='e' items='${parGravite}' varStatus='s'>${e.key}${s.last ? '' : ','}</c:forEach>"
                        data-valeurs="<c:forEach var='e' items='${parGravite}' varStatus='s'>${e.value}${s.last ? '' : ','}</c:forEach>"></canvas>
            </div>
        </div>
        <div class="card">
            <h2>Incidents par statut</h2>
            <div class="chart-zone">
                <canvas class="graphique" role="img" aria-label="Nombre d'incidents par statut"
                        data-labels="<c:forEach var='e' items='${parStatut}' varStatus='s'>${e.key}${s.last ? '' : ','}</c:forEach>"
                        data-valeurs="<c:forEach var='e' items='${parStatut}' varStatus='s'>${e.value}${s.last ? '' : ','}</c:forEach>"></canvas>
            </div>
        </div>
    </div>
</main>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.js"></script>
<script src="${ctx}/assets/js/dashboard.js"></script>
</body>
</html>
