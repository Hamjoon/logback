package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link AbstractSocketAppender#setRemoteHost(String)}.
 * The test creates a real‑method mock of the abstract class, invokes the
 * setter and verifies that the corresponding getter returns the same value.
 */
public class AbstractSocketAppender_setRemoteHost_7_SBDTest {

    @Test
    public void testSetRemoteHost() {
        // Create a mock that calls real methods for the abstract class.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define the host we want to set.
        String expectedHost = "example.com";

        // Invoke the method under test.
        appender.setRemoteHost(expectedHost);

        // Verify that the getter returns the value we set.
        assertEquals("The remote host should be stored and returned unchanged.", expectedHost, appender.getRemoteHost());
    }
}
