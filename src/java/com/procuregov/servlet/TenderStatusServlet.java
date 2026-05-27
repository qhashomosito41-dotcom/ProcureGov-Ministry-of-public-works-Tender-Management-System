package com.procuregov.servlet;

import com.procuregov.beans.TenderBean;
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
 * TenderStatusServlet — Handles manual status transitions for tenders.
 * Status transitions are enforced at the Servlet layer — a tender cannot skip a stage.
 * The "Closed" transition is automatic (done by autoClosePastDeadlineTenders).
 *
 * Permitted manual transitions:
 *   Draft → Open
 *   Closed → Under Evaluation
 *   Evaluated → Awarded  (handled by AwardServlet)
 *
 * URL: /tender/status
 *
 * @author Mosito Qhasho (2333952)
 */
public class TenderStatusServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(TenderStatusServlet.class.getName());
    private final TenderDAO tenderDAO = new TenderDAOImpl();

    /**
     * Processes a status transition request for a tender.Validates that the requested transition is permitted before applying it.
     *
     * @param request  the HTTP request (tenderId, newStatus parameters)
     * @param response the HTTP response
     * @throws javax.servlet.ServletException
     * @throws IOException if redirect fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_OFFICER)) return;

        String idParam    = request.getParameter("tenderId");
        String newStatus  = request.getParameter("newStatus");

        if (idParam == null || newStatus == null) {
            response.sendRedirect(request.getContextPath() + "/tender/list?error=Invalid+request");
            return;
        }

        try {
            int tenderId = Integer.parseInt(idParam);
            TenderBean tender = tenderDAO.findById(tenderId);

            if (tender == null) {
                response.sendRedirect(request.getContextPath() + "/tender/list?error=Tender+not+found");
                return;
            }

            if (!isTransitionAllowed(tender.getStatus(), newStatus)) {
                response.sendRedirect(request.getContextPath()
                    + "/tender/list?error=Invalid+status+transition+from+"
                    + tender.getStatus().replace(" ", "+") + "+to+" + newStatus.replace(" ", "+"));
                return;
            }

            tenderDAO.updateStatus(tenderId, newStatus);
            LOGGER.log(Level.INFO, "Status transition: tender={0} {1} \u2192 {2}", new Object[]{tenderId, tender.getStatus(), newStatus});
            response.sendRedirect(request.getContextPath() + "/tender/list?message=Tender+status+updated");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating tender status", e);
            response.sendRedirect(request.getContextPath() + "/tender/list?error=System+error+updating+status");
        }
    }

    /**
     * Validates whether a status transition is permitted by the lifecycle rules.
     * The Closed transition is automatic and cannot be triggered manually here.
     *
     * @param current  the current status
     * @param target   the requested target status
     * @return true if the transition is allowed
     */
    private boolean isTransitionAllowed(String current, String target) {
        switch (current) {
            case "Draft":            return "Open".equals(target);
            case "Closed":           return "Under Evaluation".equals(target);
            default:                 return false;
        }
    }
}
