package com.procuregov.servlet;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * OfficerDashboardServlet — Displays the Procurement Officer dashboard. Shows
 * all tenders with statuses and actions.
 */
public class OfficerDashboardServlet extends HttpServlet {

    private static final Logger LOGGER
            = Logger.getLogger(OfficerDashboardServlet.class.getName());

    private final TenderDAO tenderDAO = new TenderDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // ROLE CHECK
        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_OFFICER)) {
            return;
        }

        try {
            // Auto-close expired tenders
            tenderDAO.autoClosePastDeadlineTenders();

            // Load all tenders
            request.setAttribute("tenders", tenderDAO.findAll(null, null));

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading officer dashboard", e);

            // User-friendly message
            request.setAttribute("error", "System error loading tenders. Please try again.");
        }

        // 🚀 Forward to JSP
        request.getRequestDispatcher("/WEB-INF/views/officer/dashboard.jsp")
                .forward(request, response);
    }
}
