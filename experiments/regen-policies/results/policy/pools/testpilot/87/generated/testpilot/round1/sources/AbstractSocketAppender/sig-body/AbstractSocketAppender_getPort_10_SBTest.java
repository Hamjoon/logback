package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBTest {

    @Test
    public void testGetPort() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            // No additional behavior needed for this test.
        };

        // Define the port we want to test.
        int expectedPort = 12345;

        // Use the public setter to assign the port.
        appender.setPort(expectedPort);

        // Verify that the getter returns the same value that was set.
        assertEquals("The getPort() method should return the port set via setPort()", 
                     expectedPort, appender.getPort());
    }
}
