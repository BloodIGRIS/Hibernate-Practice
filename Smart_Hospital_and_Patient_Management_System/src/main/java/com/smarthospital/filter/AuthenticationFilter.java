package com.smarthospital.filter;

import com.smarthospital.entity.User;
import com.smarthospital.utility.WebUtil;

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
import java.util.Set;

/**
 * Protects every page behind the login screen, blocks direct access to the
 * JSP views and restricts the Users module to administrators.
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/", "/index.jsp", "/login", "/login.jsp", "/register", "/register.jsp",
            "/error.jsp", "/favicon.ico");

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String contextPath = request.getContextPath();
        String path = request.getRequestURI().substring(contextPath.length());

        boolean isStatic = path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/");
        boolean isPublic = isStatic || PUBLIC_PATHS.contains(path);

        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loggedInUser");

        // Already signed in users should not see login / register again.
        if (user != null && (path.equals("/login") || path.equals("/register")
                || path.equals("/login.jsp") || path.equals("/register.jsp"))) {
            response.sendRedirect(contextPath + "/dashboard");
            return;
        }

        // JSP views are only rendered through servlets (forward), never directly.
        if (path.startsWith("/views/")) {
            if (user == null) {
                WebUtil.flashError(request, "Please sign in to continue.");
                response.sendRedirect(contextPath + "/login");
            } else {
                response.sendRedirect(contextPath + "/dashboard");
            }
            return;
        }

        if (user == null && !isPublic) {
            if (isAjax(request)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Session expired. Please sign in again.");
            } else {
                WebUtil.flashError(request, "Please sign in to continue.");
                response.sendRedirect(contextPath + "/login");
            }
            return;
        }

        // Only administrators may open the Users module.
        if (user != null && path.startsWith("/users") && !"ADMIN".equals(user.getRole())) {
            WebUtil.flashError(request, "Administrator access is required to manage users.");
            response.sendRedirect(contextPath + "/dashboard");
            return;
        }

        chain.doFilter(servletRequest, servletResponse);
    }

    private boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }
}
