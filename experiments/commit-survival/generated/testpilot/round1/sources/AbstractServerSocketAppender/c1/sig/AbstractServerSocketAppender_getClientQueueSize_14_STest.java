package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_STest {

    @Test
    public void testGetClientQueueSize() {
        // Create a partial mock of the abstract class so that real methods are executed.
        AbstractServerSocketAppender<Object> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Configure a known queue size.
        int expectedSize = 7;
        appender.setClientQueueSize(expectedSize);

        // Verify that the getter returns the value that was set.
        assertThat(appender.getClientQueueSize(), Matchers.is(expectedSize));
    }
}
