package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractServerSocketAppender#setBacklog(int)}.
 */
public class AbstractServerSocketAppender_setBacklog_11_SBTest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a partial mock that calls real methods (so setBacklog will execute)
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Set a specific backlog value
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);

        // Use reflection to read the protected 'backlog' field
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        // Verify that the setter stored the correct value
        assertEquals("Backlog should be set to the value passed to setBacklog()", expectedBacklog, actualBacklog);
    }
}
