package com.securityapp.controller;

import com.securityapp.model.EventType;
import com.securityapp.service.LogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/** /logs : liste des événements de connexion, avec filtres (type, IP, dates). */
@WebServlet("/logs")
public class LogServlet extends HttpServlet {

    private final LogService logService = new LogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("types", EventType.values());
        try {
            String typeTexte = request.getParameter("type");
            EventType type = estVide(typeTexte) ? null : EventType.valueOf(typeTexte);
            LocalDate debut = lireDate(request.getParameter("debut"));
            LocalDate fin = lireDate(request.getParameter("fin"));

            LocalDateTime depuis = (debut == null) ? null : debut.atStartOfDay();
            // Le jour de fin est inclus : on va jusqu'au lendemain à minuit
            LocalDateTime jusqua = (fin == null) ? null : fin.plusDays(1).atStartOfDay();

            request.setAttribute("logs", logService.rechercher(type, request.getParameter("ip"), depuis, jusqua));
        } catch (IllegalArgumentException | DateTimeParseException e) {
            request.setAttribute("error", "Filtre invalide : vérifiez le type et les dates.");
            request.setAttribute("logs", List.of());
        }
        request.getRequestDispatcher("/views/logs/list.jsp").forward(request, response);
    }

    private static LocalDate lireDate(String texte) {
        return estVide(texte) ? null : LocalDate.parse(texte);
    }

    private static boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }
}
