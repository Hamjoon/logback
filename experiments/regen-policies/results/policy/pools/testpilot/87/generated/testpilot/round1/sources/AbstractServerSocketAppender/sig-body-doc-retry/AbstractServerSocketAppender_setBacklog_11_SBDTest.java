package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code setBacklog(int)} method of {@link AbstractServerSocketAppender}.
 * <p>
 * The concrete {@link ServerSocketAppender} class (which extends
 * {@code AbstractServerSocketAppender}) is used so that we do not have to provide
 * implementations for the abstract methods of {@code AbstractServerSocketAppender}
 * ourselves.  The {@code backlog} field is private in the base class, therefore
 * reflection is used to read its value for verification.
 */
public class AbstractServerSocketAppender_setBacklog_11_SBDTest {

    /** Helper that reads the private {@code backlog} field via reflection. */
    private static int getBacklog(AbstractServerSocketAppender<?> appender) {
        try {
            Field f = AbstractServerSocketAppender.class.getDeclaredField("backlog");
            f.setAccessible(true);
            return (int) f.get(appender);
        } catch (Exception e) {
            throw new AssertionError("Unable to access backlog field", e);
        }
    }

    @Test
    public void testSetBacklog() {
        // Use the concrete implementation provided by Logback.
        ServerSocketAppender<Object> appender = new ServerSocketAppender<>();

        // Verify the default backlog (implementation‑specific, usually 0)
        int defaultBacklog = getBacklog(appender);
        assertTrue("Default backlog should be non‑negative", defaultBacklog >= 0);

        // Set a specific backlog value and verify it is stored correctly
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog should be updated to the value passed to setBacklog",
                     expectedBacklog, getBacklog(appender));

        // Change the backlog again to ensure the setter works repeatedly
        expectedBacklog = 7;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog should reflect the most recent setBacklog call",
                     expectedBacklog, getBacklog(appender));
    }
}
