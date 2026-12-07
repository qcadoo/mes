package com.qcadoo.mes.basic;

import com.google.common.collect.Lists;
import com.google.common.io.Files;
import com.qcadoo.security.api.SecurityRolesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

@Service
public class MultiUploadHelper {

    public static final List<String> EXTS = Lists
            .newArrayList("GIF", "JPG", "JPEG", "PNG", "PDF", "XLS", "XLSX", "DWG", "IPT", "IAM", "IDW", "DOC", "DOCX", "TXT",
                    "CSV", "XML", "ODT", "ODS", "TIFF", "TIF", "ZIP", "BTW", "DXF", "STP", "EZPX", "PLT");

    // Only these types are displayed in the browser; any other attachment is downloaded, so uploaded
    // markup (e.g. XML or TXT containing a script) is never rendered in the application's origin.
    private static final List<String> INLINE_EXTS = Lists.newArrayList("GIF", "JPG", "JPEG", "PNG", "PDF", "TIFF", "TIF");

    @Autowired
    private SecurityRolesService securityRolesService;

    public void checkAccess(final String... roles) {
        for (String role : roles) {
            if (securityRolesService.canAccess(role)) {
                return;
            }
        }

        throw new AccessDeniedException("Access denied");
    }

    public void setDownloadHeaders(final HttpServletResponse response, final String fileName, final String contentType) {
        String fileNameToSend = fileName != null ? fileName : "attachment";
        String disposition = INLINE_EXTS.contains(Files.getFileExtension(fileNameToSend).toUpperCase()) ? "inline" : "attachment";

        response.setHeader("Content-Disposition", disposition + "; filename=\"" + toAsciiFileName(fileNameToSend)
                + "\"; filename*=UTF-8''" + encodeFileName(fileNameToSend));
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setContentType(contentType);
    }

    private String toAsciiFileName(final String fileName) {
        return fileName.replaceAll("[^\\x20-\\x7E]|[\"\\\\]", "_");
    }

    private String encodeFileName(final String fileName) {
        try {
            return URLEncoder.encode(fileName, "UTF-8").replace("+", "%20").replace("*", "%2A");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

}
