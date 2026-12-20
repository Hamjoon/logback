package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Test for {@link AbstractServerSocketAppender#getClientQueueSize()} and its
 * corresponding setter.  The test uses the concrete {@link ServerSocketAppender}
 * implementation to avoid having to provide stub implementations for the
 * abstract methods of {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SDTest {

    @Test
    public void testGetClientQueueSize() {
        // Use a concrete subclass (ServerSocketAppender) instead of an anonymous
        // implementation of the abstract class.  This avoids the need to
        // implement abstract methods such as getPST().
        ServerSocketAppender<Object> appender = new ServerSocketAppender<>();

        // Verify the default value (implementation‑defined, but we can still call it)
        int defaultSize = appender.getClientQueueSize();

        // Set a custom queue size and verify the getter returns the same value
        int expectedSize = 42;
        appender.setClientQueueSize(expectedSize);
        assertEquals(
                "The client queue size should match the value set via setClientQueueSize()",
                expectedSize,
                appender.getClientQueueSize()
        );

        // Ensure that changing the value again updates the getter accordingly
        int anotherSize = 128;
        appender.setClientQueueSize(anotherSize);
        assertEquals(
                "The client queue size should reflect the most recent set value",
                anotherSize,
                appender.getClientQueueSize()
        );

        // Finally, confirm that the default size is not accidentally equal to the test values
        assertThat(
                "Default size should differ from the test values unless the implementation uses the same default",
                defaultSize,
                Matchers.not(Matchers.isOneOf(expectedSize, anotherSize))
        );
    }
}
