package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_afterLastSlash_3_SBTest {

    @Test
    public void testAfterLastSlash() {
        // No slash present – should return the original string
        assertEquals("filename.txt", FileFilterUtil.afterLastSlash("filename.txt"));

        // Single slash – return the part after the slash
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("dir/file.txt"));

        // Multiple slashes – return the part after the last slash
        assertEquals("final.log", FileFilterUtil.afterLastSlash("a/b/c/final.log"));

        // Leading slash – treat it like any other slash
        assertEquals("root.txt", FileFilterUtil.afterLastSlash("/root.txt"));

        // Slash at the end – should return an empty string
        assertEquals("", FileFilterUtil.afterLastSlash("some/dir/"));

        // Consecutive slashes – last slash is the final one, result is empty
        assertEquals("", FileFilterUtil.afterLastSlash("path//"));

        // Slash as the only character – result should be empty
        assertEquals("", FileFilterUtil.afterLastSlash("/"));

        // Null input – the method does not guard against null, expect NPE
        try {
            FileFilterUtil.afterLastSlash(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
