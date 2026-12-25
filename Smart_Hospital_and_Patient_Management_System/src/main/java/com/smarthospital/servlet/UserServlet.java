package com.smarthospital.servlet;

import com.smarthospital.entity.User;
import com.smarthospital.service.UserService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/users")
public class UserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        try {
            request.setAttribute("users", userService.getAllUsers());
            Long editId = WebUtil.longParam(request, "edit");
            if (editId != null) {
                request.setAttribute("editUser", userService.getUser(editId));
            }
            request.getRequestDispatcher("/views/users.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/users");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        Long id = WebUtil.longParam(request, "id");
        try {
            boolean active = "true".equalsIgnoreCase(WebUtil.param(request, "active"));
            if ("create".equals(action)) {
                userService.createUser(
                        WebUtil.param(request, "username"),
                        WebUtil.param(request, "password"),
                        WebUtil.param(request, "fullName"),
                        WebUtil.param(request, "email"),
                        WebUtil.param(request, "role"),
                        active);
                WebUtil.flashSuccess(request, "User account created successfully.");
                response.sendRedirect(ctx + "/users");
            } else if ("update".equals(action)) {
                userService.updateUser(id,
                        WebUtil.param(request, "username"),
                        WebUtil.param(request, "fullName"),
                        WebUtil.param(request, "email"),
                        WebUtil.param(request, "role"),
                        active,
                        WebUtil.param(request, "password"));
                User loggedIn = (User) request.getSession().getAttribute("loggedInUser");
                if (loggedIn != null && id != null && id.equals(loggedIn.getId())) {
                    request.getSession().setAttribute("loggedInUser", userService.getUser(id));
                }
                WebUtil.flashSuccess(request, "User account updated successfully.");
                response.sendRedirect(ctx + "/users");
            } else if ("delete".equals(action)) {
                User loggedIn = (User) request.getSession().getAttribute("loggedInUser");
                userService.deleteUser(id, loggedIn == null ? null : loggedIn.getId());
                WebUtil.flashSuccess(request, "User account deleted.");
                response.sendRedirect(ctx + "/users");
            } else {
                response.sendRedirect(ctx + "/users");
            }
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            if ("update".equals(action) && id != null) {
                response.sendRedirect(ctx + "/users?edit=" + id);
            } else {
                response.sendRedirect(ctx + "/users");
            }
        }
    }
}
