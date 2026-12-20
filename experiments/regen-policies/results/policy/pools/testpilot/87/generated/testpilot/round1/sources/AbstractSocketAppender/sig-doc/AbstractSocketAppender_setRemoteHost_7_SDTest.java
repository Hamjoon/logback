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
 * Unit test for {@link AbstractSocketAppender#setRemoteHost(String)}.
 * The test uses a partial mock (CALLS_REAL_METHODS) so that the real
 * implementation of {@code setRemoteHost} and {@code getRemoteHost}
 * is exercised while avoiding the need for a concrete subclass.
 */
public class AbstractSocketAppender_setRemoteHost_7_SDTest {

    @Test
    public void testSetRemoteHost() {
        // Create a partial mock of the abstract class – real methods are invoked.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Verify default value is null before any call.
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // Set a non‑null host and verify the getter returns the same value.
        String host = "logback.example.org";
        appender.setRemoteHost(host);
        assertEquals("Remote host should match the value set", host, appender.getRemoteHost());

        // Set the host to null and verify the getter reflects the change.
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after being set to null", appender.getRemoteHost());
    }
}
