package com.procuregov.servlet;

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
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SupplierDashboardServlet — Displays supplier dashboard
 */
public class SupplierDashboardServlet extends HttpServlet {

    private static final Logger LOGGER
            = Logger.getLogger(SupplierDashboardServlet.class.getName());

    private final TenderDAO tenderDAO = new TenderDAOImpl();
    private final BidDAO bidDAO = new BidDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_SUPPLIER)) {
            return;
        }

        int supplierId = SessionUtil.getCurrentUserId(request);

        try {
            tenderDAO.autoClosePastDeadlineTenders();

            List<?> openTenders = tenderDAO.findOpenTenders();
            List<?> myBids = bidDAO.findBySupplier(supplierId);

            request.setAttribute("openTenders", openTenders);
            request.setAttribute("myBids", myBids);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading supplier dashboard", e);
            request.setAttribute("error", "System error loading dashboard.");
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/supplier/dashboard.jsp"
        ).forward(request, response);
    }
}
