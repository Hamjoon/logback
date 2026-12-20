package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AbstractServerSocketAppender_getAddress_12_SBTest {

    @Test
    public void testGetAddress() {
        // Create a mock that invokes real implementations for concrete methods
        AbstractServerSocketAppender<Object> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        String expectedAddress = "192.168.1.100";

        // Use the public setter to assign the address
        appender.setAddress(expectedAddress);

        // Verify that the getter returns the value that was set
        assertEquals(expectedAddress, appender.getAddress());
    }
}
