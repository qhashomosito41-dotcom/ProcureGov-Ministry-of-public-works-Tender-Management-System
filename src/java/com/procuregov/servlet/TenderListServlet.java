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
 * TenderListServlet — Displays all tenders with optional status/category filters.
 * Automatically closes past-deadline Open tenders on each load.
 * Uses JSTL in the JSP for all conditional display logic — no scriptlets.
 *
 * URL: /tender/list
 *
 * @author Mosito Qhasho (2333952)
 */
public class TenderListServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(TenderListServlet.class.getName());
    private final TenderDAO tenderDAO = new TenderDAOImpl();

    /**
     * Loads all tenders and forwards to the tender list JSP.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.isLoggedIn(request, response)) return;

        String statusFilter   = request.getParameter("status");
        String categoryFilter = request.getParameter("category");

        try {
            // Auto-close any past-deadline Open tenders
            tenderDAO.autoClosePastDeadlineTenders();

            request.setAttribute("tenders", tenderDAO.findAll(statusFilter, categoryFilter));
            request.setAttribute("selectedStatus",   statusFilter);
            request.setAttribute("selectedCategory", categoryFilter);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading tender list", e);
            request.setAttribute("error", "Could not load tenders. Please try again.");
        }
        request.getRequestDispatcher("/WEB-INF/views/common/tender_list.jsp").forward(request, response);
    }
}
