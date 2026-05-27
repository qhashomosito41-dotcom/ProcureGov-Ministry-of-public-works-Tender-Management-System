package com.procuregov.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

/**
 * LogoutServlet — Explicitly invalidates the HttpSession and redirects to the login page.
 * URL: /logout
 *
 * @author Mosito Qhasho (2333952)
 */
public class LogoutServlet extends HttpServlet {

    /**
     * Invalidates the current session and redirects to the login page.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws javax.servlet.ServletException
     * @throws IOException if redirect fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login?message=You+have+been+logged+out");
    }
}
