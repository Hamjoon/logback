package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import ch.qos.logback.core.util.CharSequenceToRegexMapper.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_STest {

    /**
     * Helper that creates a {@link CharSequenceState} from a plain {@link String}.
     * The {@code isEscaped} logic follows the contract used by Logback:
     * a character is considered escaped when it is preceded by an odd number of back‑slashes.
     */
    private static CharSequenceState stateOf(final String s) {
        return new CharSequenceState() {
            @Override
            public char charAt(int index) {
                return s.charAt(index);
            }

            @Override
            public int length() {
                return s.length();
            }

            @Override
            public boolean isEscaped(int index) {
                // No character before the first one can be escaped.
                if (index == 0) {
                    return false;
                }
                int backslashCount = 0;
                for (int i = index - 1; i >= 0 && s.charAt(i) == '\\'; i--) {
                    backslashCount++;
                }
                // odd number of preceding back‑slashes → escaped
                return (backslashCount % 2) == 1;
            }
        };
    }

    @Test
    public void testToRegex() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Simple pattern with wildcards that are NOT escaped.
        // "*test?.txt"  →  ".*test.\\.txt"
        CharSequenceState css1 = stateOf("*test?.txt");
        String regex1 = mapper.toRegex(css1);
        assertEquals(".*test.\\.txt", regex1);

        // Pattern where wildcards are escaped with back‑slashes.
        // "\*literal\?"  →  "\\*literal\\?"
        CharSequenceState css2 = stateOf("\\*literal\\?");
        String regex2 = mapper.toRegex(css2);
        // The back‑slashes themselves must be escaped in the resulting regex.
        assertEquals("\\\\*literal\\\\\\?", regex2);

        // Mixed pattern containing regex meta‑characters that need escaping.
        // "file[1].*?.log" → "file\\[1\\]\\. .* .\\.log"
        CharSequenceState css3 = stateOf("file[1].*?.log");
        String regex3 = mapper.toRegex(css3);
        // Expected: "file\\[1\\]\\. .* .\\.log"
        // Breaking it down:
        //   "file"          → "file"
        //   "[" and "]"    → "\\[" and "\\]"
        //   "."            → "\\."
        //   "*" (unescaped)→ ".*"
        //   "?" (unescaped)→ "."
        //   ".log"         → "\\.log"
        assertEquals("file\\[1\\]\\. .* .\\.log".replace(" ", ""), regex3);
    }
}
