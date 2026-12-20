package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.net.SocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class AbstractSocketAppender_setPort_9_STest {

    @Test
    public void testSetPort() throws Exception {
        // Create a concrete instance of a subclass of AbstractSocketAppender
        SocketAppender<Object> appender = new SocketAppender<>();

        // Access the protected 'port' field via reflection
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);

        // Verify the default value (should be 0 before any configuration)
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default port should be 0", 0, defaultPort);

        // Set a new port value
        int newPort = 12345;
        appender.setPort(newPort);

        // Verify that the internal field was updated accordingly
        int actualPort = (int) portField.get(appender);
        assertEquals("Port should be updated to the value passed to setPort()", newPort, actualPort);
    }
}
