package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_slashify_8_SBTest {

    @Test
    public void testSlashify() {
        // Typical conversion of backslashes to forward slashes
        assertEquals("a/b/c", FileFilterUtil.slashify("a\\b\\c"));

        // Strings that already contain forward slashes remain unchanged
        assertEquals("a/b/c", FileFilterUtil.slashify("a/b/c"));

        // Leading and trailing backslashes are also converted
        assertEquals("/path/to/file/", FileFilterUtil.slashify("\\path\\to\\file\\"));

        // Empty string should be returned unchanged
        assertEquals("", FileFilterUtil.slashify(""));

        // Null input is expected to throw a NullPointerException
        try {
            FileFilterUtil.slashify(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
