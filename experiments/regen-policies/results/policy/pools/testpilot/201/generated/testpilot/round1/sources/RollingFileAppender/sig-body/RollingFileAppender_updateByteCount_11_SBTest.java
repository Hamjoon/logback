package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link RollingFileAppender#updateByteCount(byte[])}.
 */
public class RollingFileAppender_updateByteCount_11_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code updateByteCount} method
     * as a public one so the test can invoke it.
     */
    private static class TestAppender extends RollingFileAppender<Object> {
        public void publicUpdateByteCount(byte[] byteArray) {
            super.updateByteCount(byteArray);
        }
    }

    /**
     * Retrieves the current {@code byteCount} field from {@link FileAppender}
     * via reflection.
     */
    private static long getByteCount(RollingFileAppender<?> appender) throws Exception {
        Field byteCountField = FileAppender.class.getDeclaredField("byteCount");
        byteCountField.setAccessible(true);
        return byteCountField.getLong(appender);
    }

    @Test
    public void testUpdateByteCount() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();

        // Ensure we start from a known state (byteCount == 0)
        long initialCount = getByteCount(appender);
        assertEquals("Initial byte count should be zero", 0L, initialCount);

        // Act & Assert: passing null must leave the count unchanged
        appender.publicUpdateByteCount(null);
        assertEquals("Byte count must remain unchanged when null is passed",
                initialCount, getByteCount(appender));

        // Act: pass a non‑null array and verify the increment
        byte[] first = new byte[5]; // length = 5
        appender.publicUpdateByteCount(first);
        assertEquals("Byte count should increase by the length of the first array",
                initialCount + 5, getByteCount(appender));

        // Act: another non‑null array
        byte[] second = new byte[3]; // length = 3
        appender.publicUpdateByteCount(second);
        assertEquals("Byte count should accumulate across calls",
                initialCount + 5 + 3, getByteCount(appender));
    }
}
