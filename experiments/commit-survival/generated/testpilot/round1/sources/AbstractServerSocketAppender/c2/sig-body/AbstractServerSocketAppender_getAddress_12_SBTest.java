package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getAddress()}.
 */
public class AbstractServerSocketAppender_getAddress_12_SBTest {

    @Test
    public void testGetAddress() {
        // Create a partial mock that calls real methods for non‑abstract members.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Set a known address using the public setter.
        String expectedAddress = "localhost:12345";
        appender.setAddress(expectedAddress);

        // Verify that the getter returns the same value that was set.
        assertEquals("The address returned by getAddress() should match the value set via setAddress().",
                expectedAddress, appender.getAddress());
    }
}
