package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setTimeout_2_STest {

    /**
     * Verifies that {@link SiftingAppenderBase#setTimeout(Duration)} correctly stores the supplied
     * {@link Duration} and updates the derived timeout in milliseconds. The test also checks that
     * passing {@code null} clears the timeout and resets the millisecond value to {@code 0}.
     */
    @Test
    public void testSetTimeout() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a concrete (minimal) implementation of the abstract class
        // --------------------------------------------------------------------
        class MinimalSiftingAppender extends SiftingAppenderBase<AppenderBase<Object>> {

            @Override
            protected AppenderBase<Object> buildAppender(String discriminatingValue) {
                // a no‑op appender – never actually used in this test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            public String getDiscriminatorKey() {
                return "key";
            }

            @Override
            public String getDiscriminatorValue(Object event) {
                return "value";
            }

            @Override
            protected boolean eventMarksEndOfLife(AppenderBase<Object> appender) {
                // For the purpose of this test the appender never marks end‑of‑life
                return false;
            }
        }

        MinimalSiftingAppender appender = new MinimalSiftingAppender();

        // --------------------------------------------------------------------
        // Act – set a non‑null timeout
        // --------------------------------------------------------------------
        Duration fiveSeconds = Duration.buildBySeconds(5); // 5 000 ms
        appender.setTimeout(fiveSeconds);

        // --------------------------------------------------------------------
        // Assert – internal fields reflect the supplied duration
        // --------------------------------------------------------------------
        Field timeoutField = SiftingAppenderBase.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        Object timeoutValue = timeoutField.get(appender);
        assertEquals("Timeout field should hold the supplied Duration", fiveSeconds, timeoutValue);

        Field timeoutMillisField = SiftingAppenderBase.class.getDeclaredField("timeoutMillis");
        timeoutMillisField.setAccessible(true);
        long timeoutMillis = (Long) timeoutMillisField.get(appender);
        assertEquals("TimeoutMillis should be the duration expressed in ms",
                fiveSeconds.getMilliseconds(), timeoutMillis);

        // --------------------------------------------------------------------
        // Act – clear the timeout by passing null
        // --------------------------------------------------------------------
        appender.setTimeout(null);

        // --------------------------------------------------------------------
        // Assert – fields are cleared / reset
        // --------------------------------------------------------------------
        timeoutValue = timeoutField.get(appender);
        assertNull("Timeout field should be null after clearing", timeoutValue);

        timeoutMillis = (Long) timeoutMillisField.get(appender);
        assertEquals("TimeoutMillis should be reset to 0 after clearing", 0L, timeoutMillis);
    }
}
