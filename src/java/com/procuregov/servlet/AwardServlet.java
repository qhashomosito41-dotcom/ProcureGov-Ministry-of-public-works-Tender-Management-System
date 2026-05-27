package com.procuregov.servlet;

import com.procuregov.beans.AwardBean;
import com.procuregov.beans.BidBean;
import com.procuregov.beans.TenderBean;
import com.procuregov.dao.AwardDAO;
import com.procuregov.dao.BidDAO;
import com.procuregov.dao.EvaluationDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.AwardDAOImpl;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.EvaluationDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.service.EmailService;
import com.procuregov.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AwardServlet — Handles contract award and award notice display.
 * Officer selects the winning supplier from the ranked evaluation leaderboard.
 * Sends email notifications to all suppliers who bid on the tender (Module 6).
 * Generates the Award Notice visible to all bidding suppliers.
 *
 * URL: /award
 *
 * @author Mosito Qhasho (2333952)
 */
public class AwardServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AwardServlet.class.getName());

    private final TenderDAO     tenderDAO     = new TenderDAOImpl();
    private final BidDAO        bidDAO        = new BidDAOImpl();
    private final AwardDAO      awardDAO      = new AwardDAOImpl();
    private final EvaluationDAO evaluationDAO = new EvaluationDAOImpl();
    private final EmailService  emailService  = new EmailService();

    /**
     * Displays the award form (ranked bid leaderboard) or the award notice.
     * For a tender in Evaluated status: shows the ranked list for officer to select winner.
     * For a tender in Awarded status: shows the formal award notice.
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

        String idParam = request.getParameter("tenderId");
        if (idParam == null) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard");
            return;
        }

        try {
            int tenderId = Integer.parseInt(idParam);
            TenderBean tender = tenderDAO.findById(tenderId);
            if (tender == null) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard");
                return;
            }
            request.setAttribute("tender", tender);

            if (null == tender.getStatus()) {
                request.setAttribute("error", "Award is not available for this tender's current status.");
                request.getRequestDispatcher("/WEB-INF/views/officer/dashboard.jsp").forward(request, response);
            } else switch (tender.getStatus()) {
                case "Awarded":
                    // Show award notice
                    AwardBean award = awardDAO.findByTender(tenderId);
                    request.setAttribute("award", award);
                    request.getRequestDispatcher("/WEB-INF/views/common/award_notice.jsp").forward(request, response);
                    break;
                case "Evaluated":
                    // Show ranked leaderboard for officer to select winner
                    List<BidBean> bids = bidDAO.findByTender(tenderId);
                    Map<Integer, Double> finalScores = new HashMap<>();
                    for (BidBean bid : bids) {
                        finalScores.put(bid.getBidId(), evaluationDAO.computeFinalScore(bid.getBidId()));
                    }   bids.sort((a, b) ->
                            Double.compare(finalScores.getOrDefault(b.getBidId(), 0.0),
                                    finalScores.getOrDefault(a.getBidId(), 0.0)));
                    request.setAttribute("bids", bids);
                    request.setAttribute("finalScores", finalScores);
                    request.getRequestDispatcher("/WEB-INF/views/officer/award_form.jsp").forward(request, response);
                    break;
                default:
                    request.setAttribute("error", "Award is not available for this tender's current status.");
                    request.getRequestDispatcher("/WEB-INF/views/officer/dashboard.jsp").forward(request, response);
                    break;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading award page", e);
            request.setAttribute("error", "System error. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/officer/dashboard.jsp").forward(request, response);
        }
    }

    /**
     * Processes the award decision submitted by the Procurement Officer.Creates the award record, marks the winning bid as Awarded and others as Not Awarded,
 transitions the tender to Awarded status, and sends email notifications to all suppliers.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws javax.servlet.ServletException
     * @throws IOException if redirect fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_OFFICER)) return;

        String tenderIdParam  = request.getParameter("tenderId");
        String bidIdParam     = request.getParameter("winningBidId");
        String awardedValue   = request.getParameter("awardedValue");
        String justification  = request.getParameter("justification");
        int officerId         = SessionUtil.getCurrentUserId(request);

        if (tenderIdParam == null || bidIdParam == null || awardedValue == null || justification == null) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=Invalid+award+data");
            return;
        }

        try {
            int tenderId      = Integer.parseInt(tenderIdParam);
            int winningBidId  = Integer.parseInt(bidIdParam);

            // Guard: prevent duplicate award (fixes SQLIntegrityConstraintViolationException)
            TenderBean existingTender = tenderDAO.findById(tenderId);
            if (existingTender == null) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=Tender+not+found");
                return;
            }
            if ("Awarded".equals(existingTender.getStatus())) {
                response.sendRedirect(request.getContextPath()
                    + "/award?tenderId=" + tenderId + "&message=This+tender+has+already+been+awarded");
                return;
            }

            // Build and persist the award record
            AwardBean award = new AwardBean();
            award.setTenderId(tenderId);
            award.setWinningBidId(winningBidId);
            award.setAwardedBy(officerId);
            award.setAwardedValue(new BigDecimal(awardedValue));
            award.setJustification(justification);
            awardDAO.createAward(award);

            // Update bid statuses
            List<BidBean> bids = bidDAO.findByTender(tenderId);
            for (BidBean bid : bids) {
                String newStatus = bid.getBidId() == winningBidId ? "Awarded" : "Not Awarded";
                bidDAO.updateStatus(bid.getBidId(), newStatus);
            }

            // Transition tender to Awarded
            tenderDAO.updateStatus(tenderId, "Awarded");
            LOGGER.log(Level.INFO, "Contract awarded: tender={0} winning bid={1}", new Object[]{tenderId, winningBidId});

            // Send email notifications (Module 6)
            try {
                // Get the full award details including tender reference and title
                AwardBean fullAward = awardDAO.findByTender(tenderId);
                String contextPath = request.getContextPath();
                String serverBase  = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
                
                // Send emails to ALL bidders
                emailService.sendAwardNotifications(bids, fullAward, serverBase + contextPath);
                LOGGER.log(Level.INFO, "Email notifications sent for tender: {0}", tenderId);
                
            } catch (SQLException e) {
                // Email failure should NOT block the award process (non-blocking as per spec)
                LOGGER.log(Level.WARNING, "Email notification failed (non-blocking) but award was successful", e);
            }

            response.sendRedirect(request.getContextPath()
                + "/award?tenderId=" + tenderId + "&message=Contract+awarded+successfully");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error processing award", e);
            response.sendRedirect(request.getContextPath()
                + "/officer/dashboard?error=System+error+processing+award");
        } catch (NumberFormatException e) {
            LOGGER.log(Level.SEVERE, "Invalid number format", e);
            response.sendRedirect(request.getContextPath()
                + "/officer/dashboard?error=Invalid+award+data");
        }
    }
}