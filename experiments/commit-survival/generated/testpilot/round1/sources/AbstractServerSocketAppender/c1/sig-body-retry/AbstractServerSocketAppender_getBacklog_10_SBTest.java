package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SBTest {

    @Test
    public void testGetBacklog() throws Exception {
        // Use the concrete ServerSocketAppender (a concrete subclass of AbstractServerSocketAppender)
        ServerSocketAppender appender = new ServerSocketAppender();

        // Arrange: set a known backlog value via reflection
        int expectedBacklog = 42;
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        backlogField.setInt(appender, expectedBacklog);

        // Act: retrieve the backlog using the method under test
        int actualBacklog = appender.getBacklog();

        // Assert: the returned value matches the one we set
        assertEquals(
                "The getBacklog() method should return the value stored in the backlog field",
                expectedBacklog,
                actualBacklog
        );
    }
}
