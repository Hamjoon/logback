package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_afterLastSlash_3_STest {

    @Test
    public void testAfterLastSlash() {
        // Normal case: a simple path with forward slashes
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("dir/subdir/file.txt"));
        // Path that contains backslashes (Windows style) – the method treats backslashes as ordinary characters,
        // so with no forward slash present the original string is returned unchanged.
        assertEquals("dir\\subdir\\file.txt", FileFilterUtil.afterLastSlash("dir\\subdir\\file.txt"));
        // No slash at all – the original string should be returned unchanged
        assertEquals("justAName", FileFilterUtil.afterLastSlash("justAName"));
        // Trailing slash – nothing follows the last slash, so an empty string is expected
        assertEquals("", FileFilterUtil.afterLastSlash("dir/subdir/"));
        // Null input – the method should gracefully return null
        assertNull(FileFilterUtil.afterLastSlash(null));
        // Single slash at the beginning – should return the part after it
        assertEquals("root", FileFilterUtil.afterLastSlash("/root"));
        // Multiple consecutive slashes – the method should consider the last slash position
        assertEquals("file", FileFilterUtil.afterLastSlash("///path///to///file"));
    }
}
