package ch.qos.logback.core.helpers;

import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class Transform_escapeTags_Test {

    /**
     * Pattern that matches any character that must be escaped.
     * It is kept for compatibility with other parts of the library,
     * although the {@code escapeTags} implementation below does not rely on it.
     */
    static final Pattern UNSAFE_XML_CHARS = Pattern.compile("[<>&'\\\"]|[\\x00-\\x1F]");

    /**
     * Replaces XML‑unsafe characters in the supplied string with their
     * corresponding entity references. Control characters in the range
     * U+0000‑U+001F are replaced by a question‑mark ('?').
     *
     * <p>If the input is {@code null}, {@code null} is returned.
     * <p>If the input does not contain any characters that need to be escaped,
     * the original string instance is returned (no new object is created).
     *
     * @param input the text to be converted; may be {@code null}
     * @return the escaped string, or {@code null} if {@code input} is {@code null}
     */
    public static String escapeTags(String input) {
        if (input == null) {
            return null;
        }
        // Fast‑path: check whether any escaping is required.
        // If none is needed we can return the original instance.
        boolean needsEscaping = false;
        for (int i = 0, len = input.length(); i < len; i++) {
            char c = input.charAt(i);
            if (c == '<' || c == '>' || c == '&' || c == '\'' || c == '"' || (c >= 0 && c <= 0x1F)) {
                needsEscaping = true;
                break;
            }
        }
        if (!needsEscaping) {
            return input;
        }
        // a bit of extra space for entities
        StringBuilder sb = new StringBuilder(input.length() + 20);
        for (int i = 0, len = input.length(); i < len; i++) {
            char c = input.charAt(i);
            switch(c) {
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '&':
                    sb.append("&amp;");
                    break;
                case '\'':
                    sb.append("&apos;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                default:
                    if (c >= 0 && c <= 0x1F) {
                        // Control characters are replaced by a question‑mark placeholder.
                        sb.append('?');
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
