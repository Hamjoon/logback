package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_afterLastSlash_3_STest {

    @Test
    public void testAfterLastSlash() {
        // Normal path with multiple slashes
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("dir/subdir/file.txt"));

        // Path that starts with a slash
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/file.txt"));

        // Path without any slash should return the original string
        assertEquals("dir", FileFilterUtil.afterLastSlash("dir"));

        // Path that ends with a slash – nothing after the last slash
        assertEquals("", FileFilterUtil.afterLastSlash("dir/"));

        // Single slash only – also results in an empty string
        assertEquals("", FileFilterUtil.afterLastSlash("/"));
    }
}
