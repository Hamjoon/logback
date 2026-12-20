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
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setBacklog method while leaving all other abstract methods untouched.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Choose a sample backlog value.
        int expectedBacklog = 42;

        // Invoke the method under test.
        appender.setBacklog(expectedBacklog);

        // Use reflection to read the private 'backlog' field and verify it was set.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        assertEquals("The backlog field should be set to the value passed to setBacklog()", 
                     expectedBacklog, actualBacklog);
    }
}
