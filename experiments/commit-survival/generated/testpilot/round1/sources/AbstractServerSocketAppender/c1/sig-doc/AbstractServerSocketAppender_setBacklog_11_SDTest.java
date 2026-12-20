package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class AbstractServerSocketAppender_setBacklog_11_SDTest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a mock that calls real methods for the abstract class
        AbstractServerSocketAppender appender = Mockito.mock(
                AbstractServerSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the private 'backlog' field via reflection
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);

        // Verify the default value (logback initializes it to 0)
        assertEquals(0, backlogField.getInt(appender));

        // Set a new backlog value and verify that the field is updated
        int expectedBacklog = 128;
        appender.setBacklog(expectedBacklog);
        assertEquals(expectedBacklog, backlogField.getInt(appender));
    }
}
