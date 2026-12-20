package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_slashify_8_SBTest {

    @Test
    public void testSlashify() {
        // Simple replacement of backslashes with forward slashes
        assertEquals("a/b/c", FileFilterUtil.slashify("a\\b\\c"));

        // Input already contains forward slashes – should remain unchanged
        assertEquals("a/b/c", FileFilterUtil.slashify("a/b/c"));

        // Mixed leading and trailing backslashes
        assertEquals("/a/b/c/", FileFilterUtil.slashify("\\a\\b\\c\\"));

        // Empty string should stay empty
        assertEquals("", FileFilterUtil.slashify(""));

        // String without any backslashes should stay unchanged
        assertEquals("abc", FileFilterUtil.slashify("abc"));

        // Consecutive backslashes should each become a forward slash
        assertEquals("a//b", FileFilterUtil.slashify("a\\\\b"));
    }
}
