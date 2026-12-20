package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FileSize_toString_3_SBTest {

    @Test
    public void testToString() {
        Object[][] cases = {
                {0L, "0 Bytes"},
                {500L, "500 Bytes"},
                {1024L, "1 KB"},
                {1500L, "1 KB"},
                {1024L * 1024L, "1 MB"},
                {1024L * 1024L + 500L, "1 MB"},
                {1024L * 1024L * 1024L, "1 GB"},
                {5L * 1024L * 1024L * 1024L, "5 GB"}
        };

        for (Object[] c : cases) {
            long size = (Long) c[0];
            String expected = (String) c[1];
            FileSize fileSize = new FileSize(size);
            assertThat("Unexpected toString() for size = " + size,
                    fileSize.toString(),
                    Matchers.is(expected));
        }
    }
}
