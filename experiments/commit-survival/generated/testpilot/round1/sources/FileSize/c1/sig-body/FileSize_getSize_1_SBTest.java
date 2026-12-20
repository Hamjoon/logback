package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.util.FileSize
// public long getSize()
// public long getSize() {
//         return size;
//     }
public class FileSize_getSize_1_SBTest {

    @Test
    public void testGetSize() {
        // Verify default size is zero
        FileSize defaultSize = new FileSize();
        assertThat("Default size should be 0", defaultSize.getSize(), Matchers.is(0L));

        // Set a specific size and verify getSize returns it
        FileSize fs = new FileSize();
        long expected = 987_654_321L;
        fs.setSize(expected);
        assertThat("getSize should return the value set via setSize", fs.getSize(), Matchers.is(expected));
    }
}
