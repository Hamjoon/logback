package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SDTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Use the concrete SocketAppender provided by Logback instead of a dummy subclass.
        SocketAppender<Object> appender = new SocketAppender<>();

        // set a specific timeout value
        int expectedTimeout = 1234;
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Use reflection to read the private field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        assertEquals("The acceptConnectionTimeout field should be updated by the setter",
                expectedTimeout, actualTimeout);
    }
}
