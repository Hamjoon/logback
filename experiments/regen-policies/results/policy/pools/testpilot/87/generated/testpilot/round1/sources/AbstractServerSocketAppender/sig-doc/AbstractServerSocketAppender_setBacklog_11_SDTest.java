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
public class AbstractServerSocketAppender_setBacklog_11_SDTest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a mock that calls real methods for concrete members.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Set a specific backlog value.
        int expectedBacklog = 128;
        appender.setBacklog(expectedBacklog);

        // Use reflection to read the private 'backlog' field.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = backlogField.getInt(appender);

        // Verify that the setter stored the correct value.
        assertEquals("Backlog should be set to the value passed to setBacklog()", 
                     expectedBacklog, actualBacklog);
    }
}
