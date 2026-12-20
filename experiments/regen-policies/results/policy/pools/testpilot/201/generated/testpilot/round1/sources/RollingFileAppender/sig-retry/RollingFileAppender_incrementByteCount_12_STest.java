package ch.qos.logback.core.rolling;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class RollingFileAppender_incrementByteCount_12_STest {

    @Test
    public void testIncrementByteCount() throws Exception {
        // Create a RollingFileAppender instance (raw type is sufficient for the test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // The field that stores the byte count changed name in newer Logback versions.
        // Try the old name first, otherwise fall back to the new name defined in the superclass.
        Field byteCountField;
        try {
            byteCountField = RollingFileAppender.class.getDeclaredField("byteCount");
        } catch (NoSuchFieldException e) {
            // In Logback 1.4+ the field is called 'currentFileSize' and lives in the superclass.
            byteCountField = RollingFileAppender.class.getSuperclass()
                                                    .getDeclaredField("currentFileSize");
        }
        byteCountField.setAccessible(true);

        // Initially the byte count should be zero
        assertEquals("Initial byteCount should be 0", 0L, byteCountField.getLong(appender));

        // Increment by a positive value and verify the update
        appender.incrementByteCount(123L);
        assertEquals("byteCount should reflect the positive increment", 123L,
                     byteCountField.getLong(appender));

        // Increment again by another positive value and verify cumulative addition
        appender.incrementByteCount(77L);
        assertEquals("byteCount should accumulate successive positive increments", 200L,
                     byteCountField.getLong(appender));

        // Pass a non‑positive value (zero) and verify that the counter resets to zero
        appender.incrementByteCount(0L);
        assertEquals("byteCount should reset to 0 when increment is non‑positive", 0L,
                     byteCountField.getLong(appender));

        // Verify that a negative increment also resets the counter
        appender.incrementByteCount(50L); // set to a non‑zero value first
        assertEquals(50L, byteCountField.getLong(appender));
        appender.incrementByteCount(-10L);
        assertEquals("byteCount should reset to 0 when increment is negative", 0L,
                     byteCountField.getLong(appender));
    }
}
