package com.securityapp.filter;

import com.securityapp.model.Role;
import com.securityapp.model.User;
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
 * Pages réservées à l'ADMIN : gestion des utilisateurs et des règles de détection.
 * Le contrôle est fait côté serveur : taper l'URL ne suffit pas.
 */
@WebFilter({"/users", "/users/*", "/rules", "/rules/*"})
public class AuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");

        if (user == null) {
            // L'ordre des filtres n'est pas garanti : on gère aussi le cas "non connecté"
            response.sendRedirect(request.getContextPath() + "/login");
        } else if (user.getRole() != Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } else {
            chain.doFilter(req, res);
        }
    }
}
