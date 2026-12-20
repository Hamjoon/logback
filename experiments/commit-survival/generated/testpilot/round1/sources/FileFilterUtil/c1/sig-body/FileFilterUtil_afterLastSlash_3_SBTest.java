package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_afterLastSlash_3_SBTest {

    @Test
    public void testAfterLastSlash() {
        // No slash present – the original string should be returned
        assertEquals("filename.txt", FileFilterUtil.afterLastSlash("filename.txt"));

        // Multiple slashes – only the part after the last slash is returned
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/path/to/file.txt"));
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("C:/windows/path/file.txt"));

        // Trailing slash – should return an empty string
        assertEquals("", FileFilterUtil.afterLastSlash("/path/to/directory/"));

        // Empty input – should return the empty string unchanged
        assertEquals("", FileFilterUtil.afterLastSlash(""));

        // Null input – the method does not guard against null and should throw NPE
        try {
            FileFilterUtil.afterLastSlash(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
