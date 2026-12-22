package com.securityapp.controller;

import com.securityapp.model.User;
import com.securityapp.service.AuthService;
import com.securityapp.service.DetectionService;
import com.securityapp.service.LogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final LogService logService = new LogService();
    private final DetectionService detectionService = new DetectionService();

    /** Affiche le formulaire, ou renvoie vers le tableau de bord si déjà connecté. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher("/views/login.jsp").forward(request, response);
    }

    /** Vérifie les identifiants et ouvre la session. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String ip = request.getRemoteAddr();

        User user = authService.login(username, password);

        // Enregistre chaque tentative ; en cas d'échec, lance la détection sur cette IP
        logService.enregistrerTentative(username, ip, user != null);
        if (user == null) {
            detectionService.analyser(ip);
        }

        if (user != null) {
            // Nouvelle session à chaque connexion (évite la fixation de session)
            HttpSession old = request.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            request.setAttribute("error", "Nom d'utilisateur ou mot de passe incorrect.");
            request.setAttribute("username", username);
            request.getRequestDispatcher("/views/login.jsp").forward(request, response);
        }
    }
}
