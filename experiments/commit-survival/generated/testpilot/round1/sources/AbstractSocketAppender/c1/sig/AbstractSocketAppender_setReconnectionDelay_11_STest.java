package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_STest {

    @Test
    public void testSetReconnectionDelay() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete setter.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>) Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // 1. Verify that a non‑null Duration is stored correctly.
        Duration fiveSeconds = new Duration(5_000L); // 5 seconds
        appender.setReconnectionDelay(fiveSeconds);

        Field field = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        field.setAccessible(true);
        Object stored = field.get(appender);
        assertNotNull("reconnectionDelay should not be null after setting a value", stored);
        assertSame("Stored Duration should be the same instance that was set", fiveSeconds, stored);

        // 2. Verify that setting null clears the field.
        appender.setReconnectionDelay(null);
        Object cleared = field.get(appender);
        assertNull("reconnectionDelay should be null after setting null", cleared);
    }
}
