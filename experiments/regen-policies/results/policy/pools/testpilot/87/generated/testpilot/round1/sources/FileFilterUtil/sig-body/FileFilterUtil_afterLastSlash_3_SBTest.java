package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class FileFilterUtil_afterLastSlash_3_SBTest {

    @Test
    public void testAfterLastSlash() {
        // No slash present – should return the original string
        assertThat(FileFilterUtil.afterLastSlash("simple.txt"), is("simple.txt"));

        // Single slash – should return the part after the slash
        assertThat(FileFilterUtil.afterLastSlash("dir/simple.txt"), is("simple.txt"));

        // Multiple slashes – should return the part after the last slash
        assertThat(FileFilterUtil.afterLastSlash("a/b/c/d.txt"), is("d.txt"));

        // Trailing slash – should return an empty string
        assertThat(FileFilterUtil.afterLastSlash("a/b/c/"), is(""));

        // Leading slash – should return the part after the slash
        assertThat(FileFilterUtil.afterLastSlash("/leading.txt"), is("leading.txt"));
    }
}
