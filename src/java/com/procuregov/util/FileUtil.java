package com.procuregov.util;

import javax.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * FileUtil — Utility for handling file uploads using the Servlet Part API.
 * Files are saved to a configurable upload directory (set in web.xml context-param).
 * Binary files are stored on the server filesystem; only the relative path is stored in the database.
 *
 * @author Mosito Qhasho (2333952)
 */
public class FileUtil {

    private static final Logger LOGGER = Logger.getLogger(FileUtil.class.getName());

    private FileUtil() {}

    /**
     * Saves an uploaded Part to the configured upload directory.
     *
     * @param part      the {@link Part} from the multipart request
     * @param uploadDir the server filesystem directory to save to
     * @param subFolder a sub-folder name (e.g., "notices" or "bids")
     * @return the relative path stored in the database (subFolder/filename)
     * @throws IOException if the file cannot be saved
     */
    public static String saveFile(Part part, String uploadDir, String subFolder) throws IOException {
        String originalName = getFileName(part);
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf('.'));
        }
        String storedName = UUID.randomUUID().toString() + extension;

        File dir = new File(uploadDir + File.separator + subFolder);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File dest = new File(dir, storedName);
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        LOGGER.log(Level.INFO, "File saved: {0}", dest.getAbsolutePath());
        return subFolder + "/" + storedName;
    }

    /**
     * Extracts the original file name from the Part's Content-Disposition header.
     *
     * @param part the uploaded Part
     * @return the original filename, or "upload" if not determinable
     */
    public static String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition == null) return "upload";
        for (String token : contentDisposition.split(";")) {
            String trimmed = token.trim();
            if (trimmed.startsWith("filename")) {
                return trimmed.substring(trimmed.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "upload";
    }

    /**
     * Returns the absolute path for a stored relative path.
     *
     * @param uploadDir    the base upload directory
     * @param relativePath the relative path stored in the database
     * @return absolute File reference
     */
    public static File getFile(String uploadDir, String relativePath) {
        return Paths.get(uploadDir, relativePath).toFile();
    }
}
