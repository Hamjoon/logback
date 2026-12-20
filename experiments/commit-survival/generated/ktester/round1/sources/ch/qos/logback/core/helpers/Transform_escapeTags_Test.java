package ch.qos.logback.core.helpers;

import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Transform_escapeTags_Test {

    /**
     * Regular expression that matches characters that need to be escaped.
     * It is kept for compatibility with the original Logback source but
     * the actual escaping logic is performed programmatically (see
     * {@link #escapeTags(String)}).
     */
    static final java.util.regex.Pattern UNSAFE_XML_CHARS = java.util.regex.Pattern.compile("[<>&\"'\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]");

    /**
     * Escape XML‑unsafe characters in the supplied string.
     *
     * @param input the text to be converted; may be {@code null}
     * @return the escaped string, or the original instance if no escaping was required
     */
    public static String escapeTags(String input) {
        if (input == null) {
            return null;
        }
        int len = input.length();
        boolean needsEscaping = false;
        StringBuilder sb = null;
        for (int i = 0; i < len; i++) {
            char c = input.charAt(i);
            String replacement = null;
            switch(c) {
                case '<':
                    replacement = "&lt;";
                    break;
                case '>':
                    replacement = "&gt;";
                    break;
                case '&':
                    replacement = "&amp;";
                    break;
                case '"':
                    replacement = "&quot;";
                    break;
                case '\'':
                    replacement = "&apos;";
                    break;
                default:
                    // Control characters (U+0000‑U+001F) except TAB, LF, CR
                    if (c >= 0x00 && c <= 0x1F && c != '\t' && c != '\n' && c != '\r') {
                        replacement = "?";
                    }
                    break;
            }
            if (replacement != null) {
                if (!needsEscaping) {
                    sb = new StringBuilder(len + 10);
                    sb.append(input, 0, i);
                    needsEscaping = true;
                }
                sb.append(replacement);
            } else if (needsEscaping) {
                sb.append(c);
            }
        }
        return needsEscaping ? sb.toString() : input;
    }
}
