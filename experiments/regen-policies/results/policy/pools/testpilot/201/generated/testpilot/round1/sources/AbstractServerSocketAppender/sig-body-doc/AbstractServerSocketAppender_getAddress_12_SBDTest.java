package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getAddress()}.
 */
public class AbstractServerSocketAppender_getAddress_12_SBDTest {

    @Test
    public void testGetAddress() {
        // Create a real‑method mock of the abstract class so that the concrete
        // implementation of setAddress / getAddress is used while all other
        // abstract methods stay mocked.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define the address we expect to retrieve.
        final String expectedAddress = "127.0.0.1";

        // Use the real setter to store the address.
        appender.setAddress(expectedAddress);

        // Verify that the getter returns exactly the value that was set.
        String actualAddress = appender.getAddress();
        assertEquals("The address returned by getAddress() should match the value set via setAddress()", 
                     expectedAddress, actualAddress);
    }
}
