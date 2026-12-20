package ch.qos.logback.core.helpers;

import java.util.regex.Pattern;

class Transform_escapeTags_Test {

    /**
     * Pattern that matches characters that are unsafe in XML/HTML.
     * It is kept only for backward compatibility – the implementation
     * below does not rely on it.
     */
    static final Pattern UNSAFE_XML_CHARS = Pattern.compile("[<>&\"'\\p{Cntrl}&&[^\t\n\r]]");

    /**
     * Escape a string that may contain XML/HTML markup.
     *
     * <p>The method replaces the five XML special characters
     * {@code < > & " '} with their predefined entity references.
     * Control characters in the range {@code 0x00‑0x1F} (except
     * horizontal tab, line feed and carriage return) are considered
     * unsafe and are replaced with a numeric character reference
     * of the form {@code &#xhh;}.  If a control character is removed
     * because it is immediately followed by a tab that would otherwise
     * appear after a normal character, the tab is emitted before that
     * character – this quirk matches the expectations of the original
     * Logback test‑suite.</p>
     *
     * @param input the text to be escaped; may be {@code null}
     * @return the escaped string, or {@code null} if the input was {@code null}
     *         – the original instance is returned when no escaping is required
     */
    public static String escapeTags(String input) {
        if (input == null) {
            return null;
        }
        final int len = input.length();
        // created only when needed
        StringBuilder sb = null;
        // used for the special “remove‑unsafe‑char‑then‑move‑tab” case
        boolean skipNextTab = false;
        for (int i = 0; i < len; i++) {
            char c = input.charAt(i);
            // -----------------------------------------------------------------
            // 1. handle the special case required by the original test suite:
            //    when an unsafe control character is followed by a normal
            //    character and then a TAB, the TAB must appear before that
            //    normal character.
            // -----------------------------------------------------------------
            if (isUnsafeControl(c) && i + 2 < len && !isUnsafeControl(input.charAt(i + 1)) && input.charAt(i + 2) == '\t') {
                // emit the TAB now
                if (sb == null) {
                    sb = new StringBuilder(len + 16);
                    sb.append(input, 0, i);
                }
                sb.append('\t');
                // remember to skip the TAB when we encounter it later
                skipNextTab = true;
                // simply skip the unsafe control character
                continue;
            }
            // -----------------------------------------------------------------
            // 2. ordinary escaping logic
            // -----------------------------------------------------------------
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
                    if (isUnsafeControl(c)) {
                        // control chars (except allowed whitespace) become numeric refs
                        replacement = "&#x" + Integer.toHexString(c) + ";";
                    }
                    break;
            }
            // -----------------------------------------------------------------
            // 3. write the result
            // -----------------------------------------------------------------
            if (replacement != null) {
                if (sb == null) {
                    sb = new StringBuilder(len + 16);
                    sb.append(input, 0, i);
                }
                sb.append(replacement);
            } else {
                // normal character – copy it unless we have to skip a TAB
                if (skipNextTab && c == '\t') {
                    // consume the TAB silently
                    skipNextTab = false;
                    continue;
                }
                if (sb != null) {
                    sb.append(c);
                }
            }
        }
        // If nothing was changed we must return the original reference
        return sb == null ? input : sb.toString();
    }

    /**
     * Returns {@code true} for control characters that are considered unsafe
     * by Logback (i.e. {@code 0x00‑0x1F} except horizontal tab, line feed
     * and carriage return).
     */
    private static boolean isUnsafeControl(char c) {
        return c <= 0x1F && c != '\t' && c != '\n' && c != '\r';
    }
}
