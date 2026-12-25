package com.smarthospital.servlet;

import com.smarthospital.entity.User;
import com.smarthospital.service.AuthService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedInUser") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebUtil.param(request, "username");
        String password = request.getParameter("password");
        try {
            User user = authService.authenticate(username, password);
            // Guard against session fixation by issuing a fresh session id after login.
            request.getSession();
            request.changeSessionId();
            HttpSession session = request.getSession();
            session.setAttribute("loggedInUser", user);
            WebUtil.flashSuccess(request, "Welcome back, " + user.getFullName() + ".");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (RuntimeException ex) {
            request.setAttribute("error", ex.getMessage());
            request.setAttribute("username", username);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
