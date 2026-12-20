package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_STest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a mock that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define a timeout value and invoke the setter.
        int timeout = 5_000; // 5 seconds
        appender.setAcceptConnectionTimeout(timeout);

        // --------------------------------------------------------------------
        // Verify the primitive field 'acceptConnectionTimeout' was set.
        // --------------------------------------------------------------------
        Field intField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        intField.setAccessible(true);
        int actualInt = (int) intField.get(appender);
        assertEquals("acceptConnectionTimeout field should match the value passed to the setter",
                timeout, actualInt);

        // --------------------------------------------------------------------
        // Verify the Duration field that represents the same timeout.
        // The exact field name may vary between Logback versions, so we locate
        // the first non‑null Duration field after the setter call.
        // --------------------------------------------------------------------
        Field[] allFields = AbstractSocketAppender.class.getDeclaredFields();
        Duration duration = null;
        for (Field f : allFields) {
            if (Duration.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Duration d = (Duration) f.get(appender);
                if (d != null) {
                    duration = d;
                    break; // we found the Duration that was set by the setter
                }
            }
        }

        assertNotNull("A Duration field representing the timeout should be non‑null after setter call", duration);
        assertEquals("Duration should represent the same timeout in milliseconds",
                timeout, duration.getMilliseconds());
    }
}
