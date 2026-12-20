package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#setPort(int)}.
 */
public class AbstractSocketAppender_setPort_9_STest {

    @Test
    public void testSetPort() throws Exception {
        // Create a partial mock that calls real methods (so setPort will execute)
        AbstractSocketAppender<Object> appender = Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // Choose a sample port number
        int expectedPort = 12345;

        // Invoke the method under test
        appender.setPort(expectedPort);

        // Use reflection to read the protected 'port' field
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        // Verify that the field was correctly updated
        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
