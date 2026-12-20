package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_afterLastSlash_3_STest {

    @Test
    public void testAfterLastSlash() {
        // typical path with multiple slashes
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("dir/subdir/file.txt"));
        // path that starts with a slash
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/file.txt"));
        // string without any slash should be returned unchanged
        assertEquals("dir", FileFilterUtil.afterLastSlash("dir"));
        // trailing slash – nothing after the last slash
        assertEquals("", FileFilterUtil.afterLastSlash("dir/"));
        // only a slash – also results in empty string
        assertEquals("", FileFilterUtil.afterLastSlash("/"));
    }
}
