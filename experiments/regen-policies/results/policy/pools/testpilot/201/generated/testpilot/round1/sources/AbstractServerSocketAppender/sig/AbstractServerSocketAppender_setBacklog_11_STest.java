package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AbstractServerSocketAppender#setBacklog(int)}.
 *
 * The {@code AbstractServerSocketAppender} is abstract, therefore we create a
 * partial mock that calls real methods (so the concrete {@code setBacklog}
 * implementation is exercised) while leaving abstract methods unimplemented.
 *
 * The test verifies that the private {@code backlog} field is updated to the
 * value supplied to the setter.
 */
public class AbstractServerSocketAppender_setBacklog_11_STest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a partial mock that invokes real methods for concrete members.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Choose a distinctive backlog value.
        int expectedBacklog = 256;

        // Invoke the method under test.
        appender.setBacklog(expectedBacklog);

        // Use reflection to read the private 'backlog' field.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        // Verify that the field was updated correctly.
        assertEquals("Backlog should be set to the value passed to setBacklog()", 
                     expectedBacklog, actualBacklog);
    }
}
