package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#setBacklog(int)}.
 */
public class AbstractServerSocketAppender_setBacklog_11_SBDTest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a mock that calls real methods so we can invoke the concrete setter.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Verify the default value (it is 0 in the Logback source, but we don't rely on it).
        // Set a new backlog value.
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);

        // Use reflection to read the private/protected 'backlog' field.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        // Assert that the setter stored the correct value.
        assertEquals("Backlog should be set to the value passed to setBacklog()", expectedBacklog, actualBacklog);
    }
}
