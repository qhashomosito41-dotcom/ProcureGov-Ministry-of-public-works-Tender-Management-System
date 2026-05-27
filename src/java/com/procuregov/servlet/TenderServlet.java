package com.procuregov.servlet;

import com.procuregov.beans.TenderBean;
import com.procuregov.dao.TenderDAO;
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
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * TenderServlet — Handles tender creation and editing for Procurement Officers.
 * File uploads are handled using the Servlet Part API (not a third-party library).
 * Tender data is encapsulated in a TenderBean before being passed to the DAO.
 *
 * URL: /tender/create
 *
 * @author Mosito Qhasho (2333952)
 */
public class TenderServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(TenderServlet.class.getName());
    private final TenderDAO tenderDAO = new TenderDAOImpl();

    /**
     * Displays the tender creation or edit form.
     * If a tenderId parameter is present, loads the existing tender for editing (Draft only).
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_OFFICER)) return;

        String idParam = request.getParameter("id");
        if (idParam != null) {
            try {
                TenderBean tender = tenderDAO.findById(Integer.parseInt(idParam));
                if (tender != null && "Draft".equals(tender.getStatus())) {
                    request.setAttribute("tender", tender);
                } else {
                    request.setAttribute("error", "Tender cannot be edited — it is no longer in Draft status.");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error loading tender for edit", e);
                request.setAttribute("error", "System error loading tender.");
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/officer/tender_form.jsp").forward(request, response);
    }

    /**
     * Processes tender creation or update.
     * Handles multipart form data including a PDF notice file upload via Part API.
     * Reference number is auto-generated server-side.
     *
     * @param request  the HTTP request (multipart/form-data)
     * @param response the HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.hasRole(request, response, SessionUtil.ROLE_OFFICER)) return;

        String uploadDir = getServletContext().getInitParameter("uploadDir");
        String idParam   = request.getParameter("tenderId");
        boolean isEdit   = (idParam != null && !idParam.isEmpty());

        try {
            TenderBean tender = new TenderBean();
            tender.setCreatedBy(SessionUtil.getCurrentUserId(request));
            tender.setTitle(request.getParameter("title"));
            tender.setCategory(request.getParameter("category"));
            tender.setDescription(request.getParameter("description"));
            tender.setEstimatedValue(new BigDecimal(request.getParameter("estimatedValue")));

            String closingStr = request.getParameter("closingDatetime");
            tender.setClosingDatetime(LocalDateTime.parse(closingStr,
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));

            // Handle optional PDF notice upload via Part API
            Part filePart = request.getPart("noticeFile");
            if (filePart != null && filePart.getSize() > 0) {
                if (filePart.getSize() > 5 * 1024 * 1024) {
                    request.setAttribute("error", "Notice file must not exceed 5 MB.");
                    request.getRequestDispatcher("/WEB-INF/views/officer/tender_form.jsp").forward(request, response);
                    return;
                }
                String savedPath = FileUtil.saveFile(filePart, uploadDir, "notices");
                tender.setNoticeFilePath(savedPath);
            }

            if (isEdit) {
                tender.setTenderId(Integer.parseInt(idParam));
                tenderDAO.updateTender(tender);
                LOGGER.log(Level.INFO, "Tender updated id={0}", idParam);
            } else {
                String refNum = tenderDAO.generateReferenceNumber();
                tender.setReferenceNumber(refNum);
                tenderDAO.createTender(tender);
                LOGGER.log(Level.INFO, "Tender created ref={0}", refNum);
            }

            // POST-Redirect-GET
            response.sendRedirect(request.getContextPath() + "/tender/list?message=Tender+saved+successfully");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving tender", e);
            request.setAttribute("error", "System error saving tender. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/officer/tender_form.jsp").forward(request, response);
        } catch (IOException | NumberFormatException | ServletException e) {
            LOGGER.log(Level.SEVERE, "Unexpected error in TenderServlet", e);
            request.setAttribute("error", "Invalid input. Please check all fields.");
            request.getRequestDispatcher("/WEB-INF/views/officer/tender_form.jsp").forward(request, response);
        }
    }
}
