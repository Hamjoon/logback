package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setBacklog(int)}.
 */
public class AbstractServerSocketAppender_setBacklog_11_SBTest {

    /**
     * Use the concrete {@link ServerSocketAppender} provided by Logback.
     * It extends {@link AbstractServerSocketAppender} and therefore gives us
     * a concrete instance that can be exercised without having to implement
     * any of the abstract members ourselves.
     */
    @Test
    public void testSetBacklog() throws Exception {
        // raw type is sufficient for the purpose of this test
        ServerSocketAppender appender = new ServerSocketAppender();

        // Verify the default value (should be 0 as per the field's initialization)
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        assertEquals("Default backlog should be 0", 0, backlogField.getInt(appender));

        // Set a new backlog value
        int newBacklog = 123;
        appender.setBacklog(newBacklog);

        // Verify that the internal field was updated
        assertEquals("Backlog should be updated to the value passed to setBacklog",
                newBacklog, backlogField.getInt(appender));
    }
}
