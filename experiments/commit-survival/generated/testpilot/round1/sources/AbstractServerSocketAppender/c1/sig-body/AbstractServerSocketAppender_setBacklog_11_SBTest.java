package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code setBacklog(int)} method of {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_setBacklog_11_SBTest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a mock that calls real methods for the abstract class.
        // The generic type parameter can be Object because we never use it in this test.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        int expectedBacklog = 12345;
        appender.setBacklog(expectedBacklog);

        // Use reflection to read the (protected) backlog field.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        assertEquals("Backlog should be set to the value passed to setBacklog()", expectedBacklog, actualBacklog);
    }
}
