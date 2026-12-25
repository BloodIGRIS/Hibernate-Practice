package com.smarthospital.servlet;

import com.smarthospital.entity.Department;
import com.smarthospital.service.DepartmentService;
import com.smarthospital.service.DoctorService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/departments")
public class DepartmentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DepartmentService departmentService = new DepartmentService();
    private final DoctorService doctorService = new DoctorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        try {
            loadPage(request);
            Long editId = WebUtil.longParam(request, "edit");
            if (editId != null) {
                request.setAttribute("editDepartment", departmentService.getDepartment(editId));
            }
            request.getRequestDispatcher("/views/departments.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/departments");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        try {
            if ("save".equals(action)) {
                Long id = WebUtil.longParam(request, "id");
                Department department = new Department(
                        WebUtil.param(request, "code"),
                        WebUtil.param(request, "name"),
                        WebUtil.param(request, "description"),
                        WebUtil.param(request, "location"),
                        WebUtil.param(request, "phone"));
                if (id != null) {
                    department.setId(id);
                    departmentService.updateDepartment(department);
                    WebUtil.flashSuccess(request, "Department '" + department.getName() + "' updated.");
                } else {
                    Department saved = departmentService.createDepartment(department);
                    WebUtil.flashSuccess(request, "Department '" + saved.getName() + "' added.");
                }
                response.sendRedirect(ctx + "/departments");
            } else if ("delete".equals(action)) {
                departmentService.deleteDepartment(WebUtil.longParam(request, "id"));
                WebUtil.flashSuccess(request, "Department deleted.");
                response.sendRedirect(ctx + "/departments");
            } else {
                response.sendRedirect(ctx + "/departments");
            }
        } catch (RuntimeException ex) {
            if ("save".equals(action)) {
                Department input = new Department(
                        WebUtil.param(request, "code"),
                        WebUtil.param(request, "name"),
                        WebUtil.param(request, "description"),
                        WebUtil.param(request, "location"),
                        WebUtil.param(request, "phone"));
                input.setId(WebUtil.longParam(request, "id"));
                request.setAttribute("editDepartment", input);
                request.setAttribute("error", ex.getMessage());
                try {
                    loadPage(request);
                } catch (RuntimeException ignored) {
                    // list stays empty; the form error is still shown
                }
                request.getRequestDispatcher("/views/departments.jsp").forward(request, response);
            } else {
                WebUtil.flashError(request, ex.getMessage());
                response.sendRedirect(ctx + "/departments");
            }
        }
    }

    private void loadPage(HttpServletRequest request) {
        request.setAttribute("departments", departmentService.getAllDepartments());
        request.setAttribute("specializations", doctorService.getSpecializations());
    }
}
