package ch.qos.logback.core.util;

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
        // Verify size 0 when constructed with 0
        FileSize zeroSize = new FileSize(0L);
        assertThat("Size should be 0 when constructed with 0", zeroSize.getSize(), Matchers.is(0L));

        // Construct with a specific size and verify getSize returns it
        long expected = 987_654_321L;
        FileSize fs = new FileSize(expected);
        assertThat("getSize should return the value passed to the constructor", fs.getSize(), Matchers.is(expected));
    }
}
