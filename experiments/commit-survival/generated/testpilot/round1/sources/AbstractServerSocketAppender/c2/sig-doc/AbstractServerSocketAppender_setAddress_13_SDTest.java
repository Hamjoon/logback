package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_SDTest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setAddress method while all other abstract methods are stubbed out.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Verify the default state (address should be null before any call)
        assertNull("Address should be null before being set", appender.getAddress());

        // Set a normal host name and verify that the getter returns the same value.
        String hostName = "localhost";
        appender.setAddress(hostName);
        assertEquals("Getter should return the value supplied to setAddress", hostName, appender.getAddress());

        // Set an IP address string and verify again.
        String ip = "192.168.1.100";
        appender.setAddress(ip);
        assertEquals("Getter should reflect the most recent address set", ip, appender.getAddress());

        // Setting the address to null should result in a null value from the getter.
        appender.setAddress(null);
        assertNull("Getter should return null after setting address to null", appender.getAddress());
    }
}
