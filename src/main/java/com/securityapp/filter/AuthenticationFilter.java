package com.securityapp.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Toute page demande d'être connecté, sauf la connexion, les fichiers CSS/JS et la page d'erreur.
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI().substring(request.getContextPath().length());

        boolean pagePublique = path.equals("/login")
                || path.startsWith("/assets/")
                || path.equals("/views/error.jsp")
                || path.equals("/")
                || path.equals("/index.jsp");

        HttpSession session = request.getSession(false);
        boolean connecte = session != null && session.getAttribute("user") != null;

        if (pagePublique || connecte) {
            if (connecte) {
                // Empêche le bouton "Retour" d'afficher une page après la déconnexion
                response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
                response.setHeader("Pragma", "no-cache");
                response.setDateHeader("Expires", 0);
            }
            chain.doFilter(req, res);
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
