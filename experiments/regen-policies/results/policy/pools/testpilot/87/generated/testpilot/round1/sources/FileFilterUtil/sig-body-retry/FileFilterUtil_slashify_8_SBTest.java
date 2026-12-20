package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_slashify_8_SBTest {

    @Test
    public void testSlashify() {
        // Simple back‑slash replacement
        assertEquals("a/b/c", FileFilterUtil.slashify("a\\b\\c"));

        // String that already uses forward slashes should remain unchanged
        assertEquals("a/b/c", FileFilterUtil.slashify("a/b/c"));

        // Mixed back‑slashes and forward slashes – all back‑slashes are converted
        assertEquals("a/b/c/d", FileFilterUtil.slashify("a\\b\\c/d"));

        // Empty string should stay empty
        assertEquals("", FileFilterUtil.slashify(""));

        // String without any slashes should stay unchanged
        assertEquals("abc", FileFilterUtil.slashify("abc"));

        // Leading and trailing back‑slashes are also converted
        assertEquals("/a/b/", FileFilterUtil.slashify("\\a\\b\\"));
    }
}
