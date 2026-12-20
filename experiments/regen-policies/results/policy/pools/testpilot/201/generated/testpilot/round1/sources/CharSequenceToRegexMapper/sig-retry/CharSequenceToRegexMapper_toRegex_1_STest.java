package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_STest {

    @Test
    public void testToRegex() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Simple pattern with wildcards that are NOT escaped.
        // "*test?.txt"  →  ".*test.\\.txt"
        String regex1 = mapper.toRegex("*test?.txt");
        assertEquals(".*test.\\.txt", regex1);

        // Pattern where wildcards are escaped with back‑slashes.
        // "\*literal\?"  →  "\\*literal\\?"
        String regex2 = mapper.toRegex("\\*literal\\?");
        // The back‑slashes themselves must be escaped in the resulting regex.
        assertEquals("\\\\*literal\\\\\\?", regex2);

        // Mixed pattern containing regex meta‑characters that need escaping.
        // "file[1].*?.log" → "file\\[1\\]\\. .* .\\.log"
        String regex3 = mapper.toRegex("file[1].*?.log");
        // Expected: "file\\[1\\]\\. .* .\\.log"
        // Removing spaces that were added for readability in the comment.
        assertEquals("file\\[1\\]\\. .* .\\.log".replace(" ", ""), regex3);
    }
}
