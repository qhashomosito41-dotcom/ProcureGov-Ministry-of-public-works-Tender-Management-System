package com.procuregov.servlet;

import com.procuregov.beans.BidBean;
import com.procuregov.beans.TenderBean;
import com.procuregov.dao.BidDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.util.FileUtil;
import com.procuregov.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * BidServlet — Handles bid submission from suppliers.
 * Enforces the closing date/time server-side using LocalDateTime comparison.
 * Enforces one-bid-per-tender per supplier.
 * Bid data is encapsulated in a BidBean before being passed to the DAO.
 *
 * URL: /bid/submit
 *
 * @author Mosito Qhasho (2333952)
 */
public class BidServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(BidServlet.class.getName());
    private final TenderDAO tenderDAO = new TenderDAOImpl();
    private final BidDAO    bidDAO    = new BidDAOImpl();

    /**
     * Displays the bid submission form for a specific tender.
     *
     * @param request  the HTTP request (tenderId parameter)
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_SUPPLIER)) return;

        String idParam = request.getParameter("tenderId");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/supplier/dashboard");
            return;
        }

        try {
            TenderBean tender = tenderDAO.findById(Integer.parseInt(idParam));
            // Check if tender exists and is Open for bidding
            if (tender == null || !"Open".equals(tender.getStatus())) {
                request.setAttribute("error", "This tender is not accepting bids.");
                request.getRequestDispatcher("/WEB-INF/views/supplier/dashboard.jsp").forward(request, response);
                return;
            }
            request.setAttribute("tender", tender);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading tender for bid", e);
            request.setAttribute("error", "System error. Please try again.");
        }
        request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
    }

    /**
     * Processes a bid submission.
     * Enforces closing date/time server-side (the JSP never makes this determination).
     * Blocks duplicate bids. Handles document upload via Part API.
     * Uses POST-Redirect-GET on success.
     *
     * @param request  the HTTP request (multipart/form-data)
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_SUPPLIER)) return;

        String uploadDir  = getServletContext().getInitParameter("uploadDir");
        int    supplierId = SessionUtil.getCurrentUserId(request);
        String idParam    = request.getParameter("tenderId");

        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/supplier/dashboard");
            return;
        }
        
        int tenderId;
        try {
            tenderId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/supplier/dashboard");
            return;
        }

        try {
            TenderBean tender = tenderDAO.findById(tenderId);

            // ========== 1. Server-side closing date enforcement ==========
            if (tender == null || !"Open".equals(tender.getStatus())
                    || LocalDateTime.now().isAfter(tender.getClosingDatetime())) {
                request.setAttribute("error", "Bid submission is closed for this tender.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }

            // ========== 2. One-bid-per-tender enforcement ==========
            if (bidDAO.hasBid(tenderId, supplierId)) {
                request.setAttribute("error", "You have already submitted a bid for this tender. Only ONE bid per tender is allowed.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }

            // ========== 3. Validate Bid Amount ==========
            String bidAmountStr = request.getParameter("bidAmount");
            if (bidAmountStr == null || bidAmountStr.isEmpty()) {
                request.setAttribute("error", "Bid amount is required.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }
            
            BigDecimal bidAmount;
            try {
                bidAmount = new BigDecimal(bidAmountStr);
                if (bidAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                request.setAttribute("error", "Bid amount must be a positive number.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }

            // ========== 4. Validate Technical Statement ==========
            String technicalStatement = request.getParameter("technicalStatement");
            if (technicalStatement == null || technicalStatement.trim().isEmpty()) {
                request.setAttribute("error", "Technical compliance statement is required.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }
            
            if (technicalStatement.length() > 600) {
                request.setAttribute("error", "Technical compliance statement must not exceed 600 characters.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }

            // ========== 5. Validate Delivery Days ==========
            String deliveryDaysStr = request.getParameter("deliveryDays");
            if (deliveryDaysStr == null || deliveryDaysStr.isEmpty()) {
                request.setAttribute("error", "Delivery timeline is required.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }
            
            int deliveryDays;
            try {
                deliveryDays = Integer.parseInt(deliveryDaysStr);
                if (deliveryDays <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                request.setAttribute("error", "Delivery timeline must be a positive number of days.");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                return;
            }

            // ========== 6. Handle supporting document upload via Part API ==========
            Part docPart = request.getPart("bidDocument");
            String docPath = null;
            if (docPart != null && docPart.getSize() > 0) {
                // Validate file size (max 10 MB)
                if (docPart.getSize() > 10 * 1024 * 1024) {
                    request.setAttribute("error", "Supporting document must not exceed 10 MB.");
                    request.setAttribute("tender", tender);
                    request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
                    return;
                }
                docPath = FileUtil.saveFile(docPart, uploadDir, "bids");
            }

            // ========== 7. Build BidBean and pass to DAO ==========
            BidBean bid = new BidBean();
            bid.setTenderId(tenderId);
            bid.setSupplierId(supplierId);
            bid.setBidAmount(bidAmount);
            bid.setTechnicalStatement(technicalStatement.trim());
            bid.setDeliveryDays(deliveryDays);
            bid.setDocumentFilePath(docPath);

            bidDAO.submitBid(bid);
            LOGGER.log(Level.INFO, "Bid submitted successfully: supplier={0} tender={1}", new Object[]{supplierId, tenderId});

            // ========== 8. POST-Redirect-GET pattern ==========
            response.sendRedirect(request.getContextPath()
                + "/supplier/dashboard?message=Your+bid+has+been+submitted+successfully");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error submitting bid", e);
            request.setAttribute("error", "System error submitting your bid. Please try again.");
            try {
                TenderBean tender = tenderDAO.findById(tenderId);
                request.setAttribute("tender", tender);
            } catch (SQLException ex) {
                // Ignore
            }
            request.getRequestDispatcher("/WEB-INF/views/supplier/bid_form.jsp").forward(request, response);
        }
    }
}