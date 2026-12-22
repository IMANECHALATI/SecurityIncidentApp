// Dessine un graphique en barres dans chaque <canvas class="graphique"> du tableau de bord.
// Les données sont écrites par dashboard.jsp : data-labels="A,B" et data-valeurs="1,2".
document.querySelectorAll("canvas.graphique").forEach(function (canvas) {
    const labels = canvas.dataset.labels.split(",");
    const valeurs = canvas.dataset.valeurs.split(",").map(Number);

    new Chart(canvas, {
        type: "bar",
        data: {
            // Le nombre est aussi écrit sous le nom : "OUVERT" puis "2"
            labels: labels.map((nom, i) => [nom, String(valeurs[i])]),
            datasets: [{
                label: "Incidents",
                data: valeurs,
                backgroundColor: "#1f5fa8",
                borderRadius: 4,
                maxBarThickness: 48
            }]
        },
        options: {
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: { callbacks: { title: (points) => labels[points[0].dataIndex] } }
            },
            scales: {
                x: { grid: { display: false } },
                y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: "#e3e8ee" } }
            }
        }
    });
});
