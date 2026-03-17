package com.tech_peak.sp.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class InputSanitizer {

    private static final Pattern SCRIPT_PATTERN = Pattern.compile(
            "<script[^>]*>.*?</script>|<script[^>]*/>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    
    private static final Pattern SQL_PATTERN = Pattern.compile(
            ".*(union|select|insert|update|delete|drop|create|alter|exec|execute|script).*",
            Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern HTML_PATTERN = Pattern.compile(
            "<[^>]+>",
            Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile(
            "[<>\"'&]"
    );

    public String sanitize(String input) {
        if (input == null) {
            return null;
        }
        
        String sanitized = input.trim();
        
        sanitized = SCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = HTML_PATTERN.matcher(sanitized).replaceAll("");
        
        return sanitized;
    }

    public boolean containsSqlInjection(String input) {
        if (input == null) {
            return false;
        }
        return SQL_PATTERN.matcher(input).matches();
    }

    public String sanitizeForSql(String input) {
        if (input == null) {
            return null;
        }
        return input.replaceAll("['\";]", "");
    }

    public String encodeHtml(String input) {
        if (input == null) {
            return null;
        }
        
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;")
                .replace("/", "&#x2F;");
    }

    public boolean isValidSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return false;
        }
        return Pattern.matches("^[a-z0-9][a-z0-9-]*[a-z0-9]$", slug) && slug.length() <= 50;
    }

    public boolean isValidDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            return false;
        }
        return Pattern.matches("^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9](\\.[a-zA-Z]{2,})+$", domain);
    }
}
