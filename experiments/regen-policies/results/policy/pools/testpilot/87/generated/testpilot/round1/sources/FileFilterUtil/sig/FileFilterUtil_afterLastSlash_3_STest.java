package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_afterLastSlash_3_STest {

    @Test
    public void testAfterLastSlash() {
        // Normal case: a simple path with forward slashes
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("dir/subdir/file.txt"));
        // Multiple slashes: should return the part after the *last* slash
        assertEquals("final", FileFilterUtil.afterLastSlash("/a/b/c/final"));
        // No slash at all: should return the original string unchanged
        assertEquals("noslash", FileFilterUtil.afterLastSlash("noslash"));
        // Trailing slash: nothing after the last slash → empty string
        assertEquals("", FileFilterUtil.afterLastSlash("path/with/trailing/"));
        // Windows style backslash separator – the method also handles File.separator
        assertEquals("winfile.log", FileFilterUtil.afterLastSlash("C:\\temp\\winfile.log"));
        // Null input should be handled gracefully (return null)
        assertNull(FileFilterUtil.afterLastSlash(null));
    }
}
