package com.example.sportsevent.config;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Custom Logback layout that extends {@link PatternLayout} and masks
 * sensitive data (e.g. passwords, tokens, API keys) from log output.
 * <p>
 * Patterns are applied after the normal layout rendering, so the
 * standard log format is preserved.
 */
public class MaskingPatternLayout extends PatternLayout {

    private static final Pattern[] MASK_PATTERNS = {
            // password=value or password:value (case-insensitive)
            Pattern.compile("(?i)(password|passwd|pwd)\\s*[=:]\\s*([^\\s&,;\"']+)"),
            // token=value
            Pattern.compile("(?i)(token|bearer|api[_-]?key|secret|authorization)\\s*[=:]\\s*([^\\s&,;\"']+)"),
            // Credit card–like numbers (13–19 digits)
            Pattern.compile("\\b(\\d{4}[- ]?\\d{4}[- ]?\\d{4}[- ]?\\d{1,7})\\b"),
    };

    @Override
    public String doLayout(ILoggingEvent event) {
        String message = super.doLayout(event);
        return maskSensitiveData(message);
    }

    private String maskSensitiveData(String message) {
        String masked = message;
        for (Pattern pattern : MASK_PATTERNS) {
            Matcher matcher = pattern.matcher(masked);
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                if (matcher.groupCount() >= 2) {
                    // Replace only the value (group 2), keep the key (group 1)
                    String replacement = matcher.group(1) + "=***";
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
                } else {
                    matcher.appendReplacement(sb, "***");
                }
            }
            matcher.appendTail(sb);
            masked = sb.toString();
        }
        return masked;
    }
}
