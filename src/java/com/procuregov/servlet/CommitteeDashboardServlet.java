package com.procuregov.servlet;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * CommitteeDashboardServlet — Displays the Evaluation Committee Member's
 * dashboard. Only shows tenders in Closed, Under Evaluation, or Evaluated
 * status. Committee members cannot see Draft or Open tenders.
 *
 * URL: /committee/dashboard
 *
 * @author Mosito Qhasho (2333952)
 */
public class CommitteeDashboardServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(CommitteeDashboardServlet.class.getName());
    private final TenderDAO tenderDAO = new TenderDAOImpl();

    /**
     * Loads tenders available for evaluation and forwards to the committee
     * dashboard JSP.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_COMMITTEE)) {
            return;
        }
        try {
            request.setAttribute("tenders", tenderDAO.findTendersForEvaluation());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading committee dashboard", e);
            request.setAttribute("error", "System error loading tenders for evaluation.");
        }
        request.getRequestDispatcher("/WEB-INF/views/committee/dashboard.jsp").forward(request, response);
    }
}
