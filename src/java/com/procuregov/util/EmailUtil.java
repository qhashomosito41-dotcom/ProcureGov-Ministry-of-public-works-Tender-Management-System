package com.procuregov.util;

import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for loading email configuration properties.
 * 
 * @author ProcureGov Team
 * @version 1.0
 */
public class EmailUtil {
    
    private static final Logger LOGGER = Logger.getLogger(EmailUtil.class.getName());
    private static Properties emailProps = null;
    
    static {
        loadProperties();
    }
    
    private static void loadProperties() {
        emailProps = new Properties();
        try (InputStream input = EmailUtil.class.getClassLoader()
                .getResourceAsStream("email.properties")) {
            if (input != null) {
                emailProps.load(input);
                LOGGER.info("Email properties loaded successfully");
            } else {
                LOGGER.warning("email.properties file not found. Email notifications disabled.");
                // Set default properties to avoid null pointer
                emailProps.setProperty("mail.smtp.host", "localhost");
                emailProps.setProperty("mail.smtp.port", "25");
                emailProps.setProperty("mail.from", "noreply@procuregov.gov.ls");
                emailProps.setProperty("mail.from.name", "ProcureGov");
                emailProps.setProperty("app.base.url", "http://localhost:8080/ProcureGov");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load email properties", e);
        }
    }
    
    /**
     * Gets email configuration property
     * 
     * @param key Property key
     * @return Property value or null
     */
    public static String getProperty(String key) {
        return emailProps.getProperty(key);
    }
    
    /**
     * Gets SMTP host
     * @return 
     */
    public static String getSmtpHost() {
        return emailProps.getProperty("mail.smtp.host");
    }
    
    /**
     * Gets SMTP port
     * @return 
     */
    public static int getSmtpPort() {
        try {
            return Integer.parseInt(emailProps.getProperty("mail.smtp.port"));
        } catch (NumberFormatException e) {
            return 587;
        }
    }
    
    /**
     * Gets SMTP username
     * @return 
     */
    public static String getSmtpUsername() {
        return emailProps.getProperty("mail.smtp.username");
    }
    
    /**
     * Gets SMTP password
     * @return 
     */
    public static String getSmtpPassword() {
        return emailProps.getProperty("mail.smtp.password");
    }
    
    /**
     * Gets sender email address
     * @return 
     */
    public static String getFromEmail() {
        return emailProps.getProperty("mail.from");
    }
    
    /**
     * Gets sender display name
     * @return 
     */
    public static String getFromName() {
        return emailProps.getProperty("mail.from.name");
    }
    
    /**
     * Gets application base URL for links
     * @return 
     */
    public static String getAppBaseUrl() {
        return emailProps.getProperty("app.base.url");
    }
    
    /**
     * Checks if authentication is required
     * @return 
     */
    public static boolean isAuthEnabled() {
        return "true".equals(emailProps.getProperty("mail.smtp.auth"));
    }
    
    /**
     * Checks if STARTTLS is enabled
     * @return 
     */
    public static boolean isStartTlsEnabled() {
        return "true".equals(emailProps.getProperty("mail.smtp.starttls.enable"));
    }
}