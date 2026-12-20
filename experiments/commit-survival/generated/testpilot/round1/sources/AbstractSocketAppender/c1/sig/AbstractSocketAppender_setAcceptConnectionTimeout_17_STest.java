package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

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

        // Verify the primitive field 'acceptConnectionTimeout' was set.
        Field intField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        intField.setAccessible(true);
        int actualInt = (int) intField.get(appender);
        assertEquals("acceptConnectionTimeout field should match the value passed to the setter",
                timeout, actualInt);

        // Verify the Duration field 'acceptConnectionTimeoutDuration' was updated accordingly.
        Field durationField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeoutDuration");
        durationField.setAccessible(true);
        Duration duration = (Duration) durationField.get(appender);
        assertNotNull("acceptConnectionTimeoutDuration should not be null after setter call", duration);
        assertEquals("Duration should represent the same timeout in milliseconds",
                timeout, duration.getMilliseconds());
    }
}
