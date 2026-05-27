package com.procuregov.service;

import com.procuregov.beans.AwardBean;
import com.procuregov.beans.BidBean;
import com.procuregov.beans.UserBean;
import com.procuregov.dao.UserDAO;
import com.procuregov.dao.impl.UserDAOImpl;
import java.io.UnsupportedEncodingException;
import java.sql.SQLException;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());

    // ================= SMTP CONFIG =================
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    private static final String SMTP_USER =
            getEnv("PROCUREGOV_SMTP_USER", "qhashomosito41@gmail.com");

    private static final String SMTP_PASS =
            getEnv("PROCUREGOV_SMTP_PASSWORD", "utagpokdrhmwsocg");

    private static final String FROM_EMAIL = SMTP_USER;
    private static final String FROM_NAME = "ProcureGov - Ministry of Public Works";

    private final UserDAO userDAO = new UserDAOImpl();

    // ================= ENV HELPER =================
    private static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value != null && !value.trim().isEmpty()) ? value : defaultValue;
    }

    // ================= MAIL SESSION =================
    private Session createMailSession() {

        if (SMTP_USER == null || SMTP_USER.isEmpty()
                || SMTP_PASS == null || SMTP_PASS.isEmpty()) {
            LOGGER.severe("❌ SMTP credentials missing. Email not configured.");
            return null;
        }

        Properties props = new Properties();

        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        props.put("mail.smtp.ssl.trust", SMTP_HOST);
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SMTP_USER, SMTP_PASS);
            }
        });
    }

    // ================= MAIN EMAIL FUNCTION =================
    public void sendAwardNotifications(List<BidBean> bids,
                                       AwardBean award,
                                       String baseUrl) {

        if (bids == null || bids.isEmpty()) {
            LOGGER.info("No bids found.");
            return;
        }

        Session session = createMailSession();
        if (session == null) return;

        session.setDebug(true);

        String url = baseUrl + "/award?tenderId=" + award.getTenderId();

        for (BidBean bid : bids) {

            try {
                UserBean supplier = userDAO.findById(bid.getSupplierId());

                if (supplier == null || supplier.getEmail() == null) {
                    LOGGER.log(Level.WARNING, "Missing supplier email: {0}", bid.getSupplierId());
                    continue;
                }

                boolean won = bid.getBidId() == award.getWinningBidId();
                String outcome = won ? "WON" : "NOT WON";

                MimeMessage message = new MimeMessage(session);

                message.setFrom(new InternetAddress(FROM_EMAIL, FROM_NAME));
                message.setRecipients(Message.RecipientType.TO,
                        InternetAddress.parse(supplier.getEmail()));

                message.setSubject("Tender Award Notification - " + award.getTenderReference());

                message.setContent(
                        buildEmail(
                                supplier.getFullName(),
                                award,
                                outcome,
                                url
                        ),
                        "text/html; charset=UTF-8"
                );

                Transport.send(message);

                LOGGER.log(Level.INFO, "\u2714 Email sent to {0}", supplier.getEmail());

            } catch (UnsupportedEncodingException | SQLException | MessagingException e) {
                LOGGER.log(Level.SEVERE, "❌ Email failed for supplier", e);
            }
        }
    }

    // ================= EMAIL BODY =================
    private String buildEmail(String name,
                              AwardBean award,
                              String outcome,
                              String url) {

        String recipientName =
                (name == null || name.trim().isEmpty()) ? "Supplier" : name;

        String outcomeColor = getOutcomeColor(outcome);
        String outcomeTextColor = getOutcomeTextColor(outcome);

        return String.format(
                "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<title>ProcureGov Tender Result</title>" +
                "</head>" +

                "<body style='margin:0; padding:0; background-color:#f4f6f9; font-family:Segoe UI, Arial, sans-serif;'>" +
                "<div style='padding:20px; max-width:600px; margin:0 auto;'>" +
                "<div style='background:white; border-radius:8px; overflow:hidden; box-shadow:0 2px 8px rgba(0,0,0,0.1);'>" +

                "<div style='background:linear-gradient(135deg, #1a5276, #1e6f5c); padding:25px; text-align:center;'>" +
                "<h2 style='color:white; margin:0;'>🏛️ ProcureGov</h2>" +
                "<p style='color:#d4e6f1; margin:5px 0 0;'>Official Tender Result Notification</p>" +
                "</div>" +

                "<div style='padding:30px;'>" +
                "<p>Dear <b style='color:#1a5276;'>%s</b>,</p>" +

                "<div style='background:#f8f9fa; border-left:4px solid %s; padding:15px; margin:20px 0;'>" +
                "<p style='margin:0; font-size:18px; font-weight:bold; color:%s;'>%s</p>" +
                "</div>" +

                "<p><b>Tender Reference:</b></p>" +
                "<p style='font-family:monospace; background:#f1f4f8; padding:10px;'>%s</p>" +

                "<div style='text-align:center; margin:30px 0;'>" +
                "<a href='%s' style='background:#1a5276; color:white; padding:12px 28px; text-decoration:none; border-radius:50px;'>View Award Notice</a>" +
                "</div>" +

                "<p>Regards,<br><b>ProcureGov Team</b></p>" +
                "</div>" +

                "</div></div>" +
                "</body></html>",

                recipientName,
                outcomeColor,
                outcomeTextColor,
                outcome,
                award.getTenderReference(),
                url
        );
    }

    // ================= STYLE HELPERS =================
    private String getOutcomeColor(String outcome) {
        if (outcome == null) return "#f39c12";

        String lower = outcome.toLowerCase();

        if (lower.contains("won") || lower.contains("awarded")) {
            return "#27ae60";
        } else if (lower.contains("not won") || lower.contains("rejected") || lower.contains("failed")) {
            return "#e74c3c";
        }
        return "#f39c12";
    }

    private String getOutcomeTextColor(String outcome) {
        return getOutcomeColor(outcome);
    }

    // ================= TEST EMAIL =================
    public boolean sendTestEmail(String to) {
        try {
            Session session = createMailSession();
            if (session == null) return false;

            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(FROM_EMAIL, FROM_NAME));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            msg.setSubject("ProcureGov Test Email");
            msg.setText("Email system is working ✔");

            Transport.send(msg);

            LOGGER.info("✔ Test email sent");
            return true;

        } catch (UnsupportedEncodingException | MessagingException e) {
            LOGGER.log(Level.SEVERE, "❌ Test email failed", e);
            return false;
        }
    }
}