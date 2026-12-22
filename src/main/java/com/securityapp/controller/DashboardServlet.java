package com.securityapp.controller;

import com.securityapp.model.Statut;
import com.securityapp.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** /dashboard : page d'accueil après la connexion. Les chiffres sont relus en base à chaque affichage. */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Map<Statut, Long> parStatut = dashboardService.parStatut();

        request.setAttribute("total", dashboardService.total());
        request.setAttribute("critiques", dashboardService.critiques());
        request.setAttribute("ouverts", parStatut.get(Statut.OUVERT));
        request.setAttribute("resolus", parStatut.get(Statut.RESOLU));
        request.setAttribute("parStatut", parStatut);
        request.setAttribute("parGravite", dashboardService.parGravite());
        request.getRequestDispatcher("/views/dashboard.jsp").forward(request, response);
    }
}
