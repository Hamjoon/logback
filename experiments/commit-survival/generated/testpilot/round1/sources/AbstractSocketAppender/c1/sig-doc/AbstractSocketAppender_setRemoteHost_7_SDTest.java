package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SDTest {

    @Test
    public void testSetRemoteHost() {
        // Create a real‑method mock of the abstract class so that we can invoke
        // the concrete setter/getter while leaving any abstract methods unimplemented.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Verify normal usage
        String host = "example.com";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be set to the value passed to setRemoteHost", host, appender.getRemoteHost());

        // Verify that setting a null value is accepted and reflected by the getter
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting null", appender.getRemoteHost());
    }
}
