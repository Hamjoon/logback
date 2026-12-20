package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCyclicBufferTracker_24_SBTest {

    /**
     * Verifies that {@link SMTPAppenderBase#setCyclicBufferTracker(CyclicBufferTracker)} stores the
     * supplied tracker in the private {@code cbTracker} field. The test covers both a non‑null
     * tracker and a {@code null} value in a single test method as required.
     */
    @Test
    public void testSetCyclicBufferTracker() throws Exception {
        // Create a concrete instance of the otherwise abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing.
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Return a dummy Layout; its behaviour is irrelevant for this test.
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
                return mockLayout;
            }
        };

        // ---- 1. Set a non‑null tracker and verify it is stored correctly ----
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = (CyclicBufferTracker<Object>) Mockito.mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(mockTracker);

        Field cbTrackerField = SMTPAppenderBase.class.getDeclaredField("cbTracker");
        cbTrackerField.setAccessible(true);
        Object storedTracker = cbTrackerField.get(appender);
        assertSame("The tracker set via setCyclicBufferTracker should be stored in the private field",
                mockTracker, storedTracker);

        // ---- 2. Set a null tracker and verify the field becomes null ----
        appender.setCyclicBufferTracker(null);
        Object storedAfterNull = cbTrackerField.get(appender);
        assertNull("Setting a null tracker should result in a null value in the private field",
                storedAfterNull);
    }
}
