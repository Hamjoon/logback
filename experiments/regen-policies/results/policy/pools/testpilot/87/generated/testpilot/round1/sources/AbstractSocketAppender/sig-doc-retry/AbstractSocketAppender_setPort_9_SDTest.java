package ch.qos.logback.core.net;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_SDTest {

    @Test
    public void testSetPort() throws Exception {
        // Use the concrete SocketAppender (a concrete subclass of AbstractSocketAppender)
        // The raw type is sufficient for the purpose of this test.
        SocketAppender appender = new SocketAppender();

        // Access the private 'port' field defined in AbstractSocketAppender
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);

        // 1. Set a typical positive port and verify
        appender.setPort(12345);
        assertEquals("Port should be set to 12345", 12345, portField.getInt(appender));

        // 2. Set zero (edge case) and verify
        appender.setPort(0);
        assertEquals("Port should be set to 0", 0, portField.getInt(appender));

        // 3. Set a negative value (even though the Javadoc says positive) and verify
        appender.setPort(-1);
        assertEquals("Port should be set to -1", -1, portField.getInt(appender));
    }
}
