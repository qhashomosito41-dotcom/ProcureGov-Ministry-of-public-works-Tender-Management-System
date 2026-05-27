package com.procuregov.servlet;

import com.procuregov.beans.BidBean;
import com.procuregov.beans.EvaluationScoreBean;
import com.procuregov.beans.TenderBean;
import com.procuregov.beans.UserBean;
import com.procuregov.dao.BidDAO;
import com.procuregov.dao.EvaluationDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.UserDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.EvaluationDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.dao.impl.UserDAOImpl;
import com.procuregov.service.EvaluationService;
import com.procuregov.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * EvaluationServlet — handles bid scoring by committee members and officers.
 *
 * CHANGE: The bid list forwarded to the JSP now includes each bid's
 * documentFilePath (already on BidBean). The JSP uses that to render a
 * download link pointing to /download?file=<path> so the evaluator can open
 * the supplier's uploaded document while scoring.
 *
 * No Java changes were needed beyond ensuring the bids list (which already
 * carries documentFilePath from BidDAOImpl.mapRow) is passed through — it
 * already was. The key fix is in the JSP (evaluation_panel.jsp) where the
 * download link is added. However, the servlet now also explicitly sets a
 * "downloadBaseUrl" attribute so the JSP does not need to hardcode a path.
 */
public class EvaluationServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(EvaluationServlet.class.getName());

    private final TenderDAO     tenderDAO;
    private final BidDAO        bidDAO;
    private final EvaluationDAO evaluationDAO;
    private final UserDAO       userDAO;
    private final EvaluationService evalService;

    public EvaluationServlet() {
        this.tenderDAO     = new TenderDAOImpl();
        this.bidDAO        = new BidDAOImpl();
        this.evaluationDAO = new EvaluationDAOImpl();
        this.userDAO       = new UserDAOImpl();
        this.evalService   = new EvaluationService();
    }

    // -----------------------------------------------------------------------
    // GET — load the evaluation panel
    // -----------------------------------------------------------------------
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.hasAnyRole(request, response,
                new String[]{"PROCUREMENT_OFFICER", "EVALUATION_COMMITTEE_MEMBER"})) {
            return;
        }

        String idParam = request.getParameter("tenderId");
        if (idParam == null) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard");
            return;
        }

        try {
            int tenderId    = Integer.parseInt(idParam);
            int evaluatorId = SessionUtil.getCurrentUserId(request);

            TenderBean tender = tenderDAO.findById(tenderId);
            if (tender == null ||
                    (!tender.getStatus().equals("Under Evaluation") &&
                     !tender.getStatus().equals("Evaluated"))) {
                request.setAttribute("error", "Evaluation panel is not available for this tender.");
                request.getRequestDispatcher("/WEB-INF/views/officer/dashboard.jsp")
                       .forward(request, response);
                return;
            }

            // Load all bids for this tender.
            // BidBean already carries documentFilePath from BidDAOImpl.mapRow,
            // so the JSP can use bid.getDocumentFilePath() to build a download link.
            List<BidBean> bids = bidDAO.findByTender(tenderId);

            // Load this evaluator's existing scores (so pre-filled form is shown)
            Map<Integer, EvaluationScoreBean> myScores = new HashMap<>();
            for (BidBean bid : bids) {
                EvaluationScoreBean existing = evaluationDAO.findScore(bid.getBidId(), evaluatorId);
                if (existing != null) {
                    myScores.put(bid.getBidId(), existing);
                }
            }

            boolean hasSubmittedAll = bids.stream()
                    .allMatch(b -> myScores.containsKey(b.getBidId()));

            // If tender is fully evaluated, compute final scores and sort
            Map<Integer, Double> finalScores = new HashMap<>();
            if ("Evaluated".equals(tender.getStatus())) {
                for (BidBean bid : bids) {
                    finalScores.put(bid.getBidId(),
                            evaluationDAO.computeFinalScore(bid.getBidId()));
                }
                bids.sort((a, b) -> Double.compare(
                        finalScores.getOrDefault(b.getBidId(), 0.0),
                        finalScores.getOrDefault(a.getBidId(), 0.0)));
            }

            request.setAttribute("tender",          tender);
            request.setAttribute("bids",            bids);
            request.setAttribute("myScores",        myScores);
            request.setAttribute("hasSubmittedAll", hasSubmittedAll);
            request.setAttribute("finalScores",     finalScores);

            // NEW: pass the download base URL so the JSP can build links cleanly
            // e.g.  ${downloadBaseUrl}?file=${bid.documentFilePath}
            request.setAttribute("downloadBaseUrl",
                    request.getContextPath() + "/download");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading evaluation panel", e);
            request.setAttribute("error", "System error loading evaluation data.");
        }

        request.getRequestDispatcher("/WEB-INF/views/committee/evaluation_panel.jsp")
               .forward(request, response);
    }

    // -----------------------------------------------------------------------
    // POST — save one evaluator's score for one bid
    // -----------------------------------------------------------------------
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.hasAnyRole(request, response,
                new String[]{"PROCUREMENT_OFFICER", "EVALUATION_COMMITTEE_MEMBER"})) {
            return;
        }

        int    evaluatorId   = SessionUtil.getCurrentUserId(request);
        String tenderIdParam = request.getParameter("tenderId");
        String bidIdParam    = request.getParameter("bidId");
        String techScoreParam = request.getParameter("technicalScore");

        if (tenderIdParam == null || bidIdParam == null || techScoreParam == null) {
            response.sendRedirect(request.getContextPath()
                    + "/evaluation?tenderId=" + tenderIdParam + "&error=Invalid+input");
            return;
        }

        try {
            int    tenderId  = Integer.parseInt(tenderIdParam);
            int    bidId     = Integer.parseInt(bidIdParam);
            double techScore = Double.parseDouble(techScoreParam);

            if (techScore < 0 || techScore > 100) {
                response.sendRedirect(request.getContextPath()
                        + "/evaluation?tenderId=" + tenderId
                        + "&error=Technical+score+must+be+between+0+and+100");
                return;
            }

            List<BidBean> allBids = bidDAO.findByTender(tenderId);
            BidBean thisBid = allBids.stream()
                    .filter(b -> b.getBidId() == bidId)
                    .findFirst()
                    .orElse(null);

            if (thisBid == null) {
                response.sendRedirect(request.getContextPath()
                        + "/evaluation?tenderId=" + tenderId + "&error=Bid+not+found");
                return;
            }

            // Build and save the score
            EvaluationScoreBean score = evalService.buildScoreBean(thisBid, allBids, evaluatorId, techScore);
            evaluationDAO.saveScore(score);

            // Check if all evaluators have scored all bids — if so, auto-advance tender
            List<Integer> evaluatorIds = userDAO.findAllEvaluators()
                    .stream()
                    .map(UserBean::getUserId)
                    .collect(Collectors.toList());

            if (evaluationDAO.allScoresSubmitted(tenderId, evaluatorIds)) {
                tenderDAO.updateStatus(tenderId, "Evaluated");
                LOGGER.log(Level.INFO, "Tender {0} auto-transitioned to Evaluated", tenderId);
            }

            response.sendRedirect(request.getContextPath()
                    + "/evaluation?tenderId=" + tenderId
                    + "&message=Score+submitted+successfully");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving evaluation score", e);
            response.sendRedirect(request.getContextPath()
                    + "/evaluation?tenderId=" + tenderIdParam
                    + "&error=System+error+saving+score");
        }
    }
}
