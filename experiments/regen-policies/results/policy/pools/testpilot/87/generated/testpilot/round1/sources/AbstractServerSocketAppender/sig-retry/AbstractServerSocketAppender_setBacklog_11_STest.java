package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import javax.net.ServerSocketFactory;

/**
 * Test for {@link AbstractServerSocketAppender#setBacklog(int)}.
 */
public class AbstractServerSocketAppender_setBacklog_11_STest {

    /**
     * Concrete implementation of the abstract class so that we can instantiate it.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Use the default factory – the test does not open any sockets.
            return ServerSocketFactory.getDefault();
        }

        // The abstract method getPST() must be implemented; it is not used in this test,
        // so we simply return null.
        @Override
        protected ServerSocket getPST() {
            return null;
        }
    }

    @Test
    public void testSetBacklog() throws Exception {
        // Arrange: create an instance of the concrete test appender.
        TestAppender appender = new TestAppender();

        // Act: set a specific backlog value.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);

        // Assert: the private field 'backlog' must contain the value we set.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);
        assertEquals("Backlog field should be updated by setBacklog()", expectedBacklog, actualBacklog);
    }
}
