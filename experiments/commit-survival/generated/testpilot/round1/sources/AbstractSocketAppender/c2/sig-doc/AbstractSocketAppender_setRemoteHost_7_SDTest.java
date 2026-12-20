package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SDTest {

    @Test
    public void testSetRemoteHost() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Initially the remote host should be null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a non‑null host and verify the getter returns the same value.
        String host = "example.com";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be the value that was set", host, appender.getRemoteHost());

        // Setting the host to null should clear the value.
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after being set to null", appender.getRemoteHost());
    }
}
