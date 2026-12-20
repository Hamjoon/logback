package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setTimeout_2_SBTest {

    @Test
    public void testSetTimeout() throws Exception {
        // Create a minimal concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // Return a dummy appender – its behaviour is irrelevant for this test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test we never consider an event as marking end‑of‑life
                return false;
            }
        };

        // 1. Verify that a non‑null Duration is stored correctly
        Duration fiveSeconds = Duration.parse("5 seconds");
        appender.setTimeout(fiveSeconds);

        Field timeoutField = SiftingAppenderBase.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        Object storedTimeout = timeoutField.get(appender);
        assertSame("The timeout field should reference the Duration that was set", fiveSeconds, storedTimeout);

        // 2. Verify that setting null clears the field
        appender.setTimeout(null);
        assertNull("The timeout field should be null after setting a null Duration", timeoutField.get(appender));
    }
}
