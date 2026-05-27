package com.procuregov.servlet;

import com.procuregov.beans.TenderBean;
import com.procuregov.dao.BidDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.BidDAOImpl;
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
 * TenderDetailServlet — Displays full details for a single tender.
 * For suppliers, shows a Submit Bid button only if the tender is Open and they have not yet bid.
 *
 * URL: /tender/detail
 *
 * @author Mosito Qhasho (2333952)
 */
public class TenderDetailServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(TenderDetailServlet.class.getName());
    private final TenderDAO tenderDAO = new TenderDAOImpl();
    private final BidDAO    bidDAO    = new BidDAOImpl();

    /**
     * Loads a tender's full details and forwards to the detail view.
     *
     * @param request  the HTTP request (tenderId parameter)
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.isLoggedIn(request, response)) return;

        String idParam = request.getParameter("id");
        if (idParam == null) {
            response.sendRedirect(request.getContextPath() + "/tender/list");
            return;
        }

        try {
            TenderBean tender = tenderDAO.findById(Integer.parseInt(idParam));
            if (tender == null) {
                request.setAttribute("error", "Tender not found.");
                request.getRequestDispatcher("/WEB-INF/views/common/tender_list.jsp").forward(request, response);
                return;
            }

            request.setAttribute("tender", tender);

            // For suppliers, check if they have already submitted a bid
            String role = SessionUtil.getCurrentUserRole(request);
            if (SessionUtil.ROLE_SUPPLIER.equals(role)) {
                int supplierId = SessionUtil.getCurrentUserId(request);
                boolean hasBid = bidDAO.hasBid(tender.getTenderId(), supplierId);
                request.setAttribute("hasBid", hasBid);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading tender detail", e);
            request.setAttribute("error", "System error loading tender details.");
        }

        request.getRequestDispatcher("/WEB-INF/views/common/tender_detail.jsp").forward(request, response);
    }
}
