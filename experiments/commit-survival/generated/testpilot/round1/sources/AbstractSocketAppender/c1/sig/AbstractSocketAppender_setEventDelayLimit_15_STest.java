package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_STest {

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Create a partial mock of the abstract class that calls real methods
        AbstractSocketAppender<Object> appender = Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // Prepare a Duration instance (5 seconds)
        Duration fiveSeconds = new Duration(5_000L);

        // Invoke the method under test
        appender.setEventDelayLimit(fiveSeconds);

        // Use reflection to read the private/protected field 'eventDelayLimit'
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Object fieldValue = field.get(appender);

        // Verify that the field was set correctly
        assertEquals("eventDelayLimit should be set to the provided Duration",
                fiveSeconds, fieldValue);

        // Also verify that setting a null value clears the field (if allowed)
        appender.setEventDelayLimit(null);
        Object nullValue = field.get(appender);
        assertNull("eventDelayLimit should be null after setting null", nullValue);
    }
}
