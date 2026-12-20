package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#setTimeout(Duration)}.
 */
public class SiftingAppenderBase_setTimeout_2_SBTest {

    @Test
    public void testSetTimeout() throws Exception {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object eventObject) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test we never consider an event as end‑of‑life
                return false;
            }

            @Override
            public void start() {
                // No‑op
            }

            @Override
            public void stop() {
                // No‑op
            }
        };

        // 1. Verify that a non‑null Duration is stored correctly
        Duration fiveSeconds = Duration.valueOf("5 seconds");
        appender.setTimeout(fiveSeconds);

        // Try to read the private field via reflection (the class does not expose a public getter)
        Field timeoutField = SiftingAppenderBase.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        Object storedValue = timeoutField.get(appender);
        assertEquals("Timeout should be set to the supplied Duration", fiveSeconds, storedValue);

        // 2. Verify that setting a null timeout clears the field
        appender.setTimeout(null);
        Object clearedValue = timeoutField.get(appender);
        assertNull("Timeout should be null after setting null", clearedValue);
    }
}
