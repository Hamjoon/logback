package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setPort(int)}.
 * The test creates a concrete {@link SocketAppender} (a concrete subclass of
 * {@link AbstractSocketAppender}) and verifies that the supplied port value is
 * stored in the private {@code port} field.
 */
public class AbstractSocketAppender_setPort_9_SDTest {

    @Test
    public void testSetPort() throws Exception {
        // Arrange: create a concrete appender instance
        SocketAppender appender = new SocketAppender();

        // Act: set a known positive port value
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Use reflection to read the private 'port' field from AbstractSocketAppender
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        // Assert: the internal field must match the value supplied to setPort
        assertEquals(
                "The port field should be set to the value passed to setPort()",
                expectedPort,
                actualPort);
    }
}
