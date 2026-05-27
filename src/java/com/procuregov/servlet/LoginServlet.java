package com.procuregov.servlet;

import com.procuregov.beans.UserBean;
import com.procuregov.dao.UserDAO;
import com.procuregov.dao.impl.UserDAOImpl;
import com.procuregov.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * LoginServlet — handles user authentication.
 *
 * FIX: Failed login attempt counter is now tracked PER EMAIL ADDRESS in the
 * database (via UserDAO.incrementFailedAttempts / resetFailedAttempts) instead
 * of in the HTTP session.  This means:
 *   - User A's failures never affect User B's count.
 *   - The counter persists across browser sessions / multiple browsers.
 *   - On a successful login the counter resets to 0 for that account only.
 */
public class LoginServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    // Lock threshold and duration — unchanged from original
    private static final int MAX_ATTEMPTS    = 3;
    private static final int LOCK_TIME_MINUTES = 15;

    private final UserDAO userDAO;

    public LoginServlet() {
        this.userDAO = new UserDAOImpl();
    }

    // -----------------------------------------------------------------------
    // GET — show login page (redirect if already logged in)
    // -----------------------------------------------------------------------
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            redirectToDashboard(response, request, (String) session.getAttribute("userRole"));
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    // -----------------------------------------------------------------------
    // POST — authenticate the user
    // -----------------------------------------------------------------------
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        email = (email != null) ? email.trim().toLowerCase() : "";
        String password = request.getParameter("password");

        // Basic validation
        if (email.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Email and password are required.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        try {
            UserBean user = userDAO.findByEmail(email);

            // ----------------------------------------------------------------
            // ACCOUNT LOCK CHECK
            // The lock state is stored in the DB on the user record, so it is
            // completely independent of who is using which browser/session.
            // ----------------------------------------------------------------
            if (user != null && user.isLocked()) {
                LocalDateTime lockedUntil = user.getLockedUntil();

                if (lockedUntil == null) {
                    // Permanently locked — admin must intervene
                    request.setAttribute("error", "Account is locked. Please contact the administrator.");
                    request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                    return;
                }

                if (!lockedUntil.isBefore(LocalDateTime.now())) {
                    // Still within the lock window
                    request.setAttribute("error",
                            "Account locked. Try again after: " + lockedUntil);
                    request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                    return;
                }

                // Lock period has passed — auto-unlock and reset counter
                userDAO.unlockAccount(email);
                userDAO.resetFailedAttempts(email);   // <-- NEW: reset counter on unlock
                user.setLocked(false);
            }

            // ----------------------------------------------------------------
            // PASSWORD CHECK
            // ----------------------------------------------------------------
            if (user != null && PasswordUtil.verify(password, user.getPasswordHash())) {

                // SUCCESS — reset the per-account failed attempt counter
                userDAO.resetFailedAttempts(email);   // <-- NEW: reset on successful login

                // Build session
                HttpSession session = request.getSession(true);
                session.setAttribute("userId",   user.getUserId());
                session.setAttribute("userRole", user.getRoleName());
                session.setAttribute("userName", user.getFullName());

                LOGGER.log(Level.INFO, "Login successful: {0}", email);
                redirectToDashboard(response, request, user.getRoleName());
                return;
            }

            // ----------------------------------------------------------------
            // FAILED ATTEMPT
            // Increment the counter for THIS specific email in the database.
            // Other users' counters are completely unaffected.
            // ----------------------------------------------------------------
            if (user != null) {
                // Increment in DB and retrieve new count
                int attempts = userDAO.incrementFailedAttempts(email);  // <-- NEW method

                if (attempts >= MAX_ATTEMPTS) {
                    // Lock this specific account
                    userDAO.lockAccount(email, LOCK_TIME_MINUTES);
                    request.setAttribute("error",
                            "Too many failed attempts. Account locked for " + LOCK_TIME_MINUTES + " minutes.");
                } else {
                    request.setAttribute("error",
                            "Invalid email or password. Attempt " + attempts + " of " + MAX_ATTEMPTS);
                }
            } else {
                // Email not found — give a generic message (don't reveal whether email exists)
                request.setAttribute("error", "Invalid email or password.");
            }

            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during login", e);
            request.setAttribute("error", "System error. Please try again later.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }

    // -----------------------------------------------------------------------
    // Helper — redirect to the correct dashboard based on role
    // -----------------------------------------------------------------------
    private void redirectToDashboard(HttpServletResponse response,
                                     HttpServletRequest  request,
                                     String role) throws IOException {
        String ctx = request.getContextPath();
        switch (role) {
            case "SUPPLIER":
                response.sendRedirect(ctx + "/supplier/dashboard");
                break;
            case "PROCUREMENT_OFFICER":
                response.sendRedirect(ctx + "/officer/dashboard");
                break;
            case "EVALUATION_COMMITTEE_MEMBER":
                response.sendRedirect(ctx + "/committee/dashboard");
                break;
            default:
                response.sendRedirect(ctx + "/login?error=Unknown+role");
        }
    }
}
