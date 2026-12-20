package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractServerSocketAppender#setBacklog(int)}.
 * <p>
 * The test creates a real‑method mock of the abstract class, invokes {@code setBacklog},
 * and then verifies (via reflection) that the internal {@code backlog} field has been
 * updated accordingly.
 * </p>
 */
public class AbstractServerSocketAppender_setBacklog_11_STest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a mock that calls real methods for the abstract class.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Define a backlog value and invoke the method under test.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);

        // Use reflection to read the private 'backlog' field.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        // Verify that the field was set correctly.
        assertEquals("Backlog should be set to the value passed to setBacklog()", 
                     expectedBacklog, actualBacklog);
    }
}
