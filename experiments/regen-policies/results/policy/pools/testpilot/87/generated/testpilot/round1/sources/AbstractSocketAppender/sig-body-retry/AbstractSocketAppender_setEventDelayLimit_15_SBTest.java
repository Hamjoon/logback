package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBTest {

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Create a minimal concrete instance of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            // AbstractSocketAppender defines an additional abstract method getPST().
            // For the purpose of this test we can simply return null.
            @Override
            protected PostProcessor<Object> getPST() {
                return null;
            }
        };

        // Verify that a non‑null Duration is stored correctly
        Duration nonNullDelay = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(nonNullDelay);

        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Object storedValue = field.get(appender);
        assertSame("The stored Duration should be the same instance that was set", nonNullDelay, storedValue);

        // Verify that setting null clears the field
        appender.setEventDelayLimit(null);
        assertNull("The stored Duration should be null after setting null", field.get(appender));
    }
}
