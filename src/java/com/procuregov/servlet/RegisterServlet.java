package com.procuregov.servlet;

import com.procuregov.beans.UserBean;
import com.procuregov.dao.UserDAO;
import com.procuregov.dao.impl.UserDAOImpl;
import com.procuregov.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * RegisterServlet — Handles supplier self-registration.
 * Ministry staff accounts are seeded directly in the database; only suppliers self-register.
 *
 * URL: /register
 *
 * @author Mosito Qhasho (2333952)
 */
public class RegisterServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(RegisterServlet.class.getName());
    private final UserDAO userDAO = new UserDAOImpl();

    /**
     * Displays the supplier registration form.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    /**
     * Processes the registration form. Validates inputs, generates a registration number,
     * hashes the password with SHA-256, and persists the new supplier account.
     * Redirects to login on success using POST-Redirect-GET pattern.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName  = request.getParameter("fullName");
        String email     = request.getParameter("email");
        String address   = request.getParameter("physicalAddress");
        String contact   = request.getParameter("contactNumber");
        String password  = request.getParameter("password");
        String confirm   = request.getParameter("confirmPassword");

        // Basic server-side validation
        if (fullName == null || fullName.trim().isEmpty()
         || email == null || email.trim().isEmpty()
         || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "All fields are mandatory.");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirm)) {
            request.setAttribute("error", "Passwords do not match.");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        try {
            // Check for duplicate email (use normalised form)
            String normEmail = email.trim().toLowerCase();
            if (userDAO.findByEmail(normEmail) != null) {
                request.setAttribute("error", "An account with this email already exists.");
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                return;
            }

            String regNumber = userDAO.generateSupplierRegNumber();

            UserBean user = new UserBean();
            user.setFullName(fullName.trim());
            user.setEmail(normEmail);
            user.setPhysicalAddress(address);
            user.setContactNumber(contact);
            user.setRegNumber(regNumber);
            user.setPasswordHash(PasswordUtil.hash(password));

            userDAO.registerSupplier(user);
            LOGGER.log(Level.INFO, "New supplier registered: {0}", email);

            // POST-Redirect-GET
            response.sendRedirect(request.getContextPath()
                + "/login?message=Registration+successful.+Your+registration+number+is+" + regNumber);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error during registration for email=" + email, e);
            request.setAttribute("error", "A system error occurred. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        }
    }
}
