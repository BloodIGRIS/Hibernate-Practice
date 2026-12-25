package com.smarthospital.utility;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Small helpers shared by servlets for flash messages and URL redirects.
 */
public final class WebUtil {

    private WebUtil() {
    }

    /** Stores a one-time success message shown after a redirect. */
    public static void flashSuccess(HttpServletRequest request, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("flashSuccess", message);
    }

    /** Stores a one-time error message shown after a redirect. */
    public static void flashError(HttpServletRequest request, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("flashError", message);
    }

    /** Reads a trimmed request parameter, returning an empty string when absent. */
    public static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    public static Long longParam(HttpServletRequest request, String name) {
        String value = param(request, name);
        if (value.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
