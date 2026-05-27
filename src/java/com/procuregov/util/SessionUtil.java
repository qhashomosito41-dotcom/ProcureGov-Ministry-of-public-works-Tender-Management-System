package com.procuregov.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

/**
 * SessionUtil — Centralised session validation and role-guard utility.
 * Called from every protected Servlet to verify session validity and role.
 * Unauthorised access is redirected to login with an "Access Denied" message.
 *
 * @author Mosito Qhasho (2333952)
 */
public class SessionUtil {

    public static final String ROLE_SUPPLIER    = "SUPPLIER";
    public static final String ROLE_OFFICER     = "PROCUREMENT_OFFICER";
    public static final String ROLE_COMMITTEE   = "EVALUATION_COMMITTEE_MEMBER";

    private SessionUtil() {}

    /**
     * Checks if the current request has a valid session with a logged-in user.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return true if session is valid, false (and redirect issued) otherwise
     * @throws IOException if redirect fails
     */
    public static boolean isLoggedIn(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?error=Please+log+in+to+continue");
            return false;
        }
        return true;
    }

    /**
     * Checks that the logged-in user has exactly the required role.
     * Redirects with an Access Denied message if the role does not match.
     *
     * @param request      the HTTP request
     * @param response     the HTTP response
     * @param requiredRole the role constant required for this resource
     * @return true if the user holds the required role
     * @throws IOException if redirect fails
     */
    public static boolean hasRole(HttpServletRequest request, HttpServletResponse response,
                                  String requiredRole) throws IOException {
        if (!isLoggedIn(request, response)) return false;
        HttpSession session = request.getSession(false);
        String userRole = (String) session.getAttribute("userRole");
        if (!requiredRole.equals(userRole)) {
            response.sendRedirect(request.getContextPath() + "/login?error=Access+Denied");
            return false;
        }
        return true;
    }

    /**
     * Checks that the logged-in user has one of the allowed roles.
     *
     * @param request      the HTTP request
     * @param response     the HTTP response
     * @param allowedRoles varargs of allowed role constants
     * @return true if the user holds at least one allowed role
     * @throws IOException if redirect fails
     */
    public static boolean hasAnyRole(HttpServletRequest request, HttpServletResponse response,
                                     String... allowedRoles) throws IOException {
        if (!isLoggedIn(request, response)) return false;
        HttpSession session = request.getSession(false);
        String userRole = (String) session.getAttribute("userRole");
        for (String role : allowedRoles) {
            if (role.equals(userRole)) return true;
        }
        response.sendRedirect(request.getContextPath() + "/login?error=Access+Denied");
        return false;
    }

    /**
     * Retrieves the current user's ID from the session.
     *
     * @param request the HTTP request
     * @return user ID or -1 if not found
     */
    public static int getCurrentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) return -1;
        return (int) session.getAttribute("userId");
    }

    /**
     * Retrieves the current user's role from the session.
     *
     * @param request the HTTP request
     * @return role string or null
     */
    public static String getCurrentUserRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute("userRole");
    }
}
