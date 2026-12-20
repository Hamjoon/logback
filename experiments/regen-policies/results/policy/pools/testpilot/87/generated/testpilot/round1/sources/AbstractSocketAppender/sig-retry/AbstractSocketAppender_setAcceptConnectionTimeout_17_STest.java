package ch.qos.logback.core.net;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setAcceptConnectionTimeout_17_STest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Use a concrete subclass of AbstractSocketAppender provided by Logback
        SocketAppender<Object> appender = new SocketAppender<>();

        // Act: set a specific timeout value
        int expectedTimeout = 7_500; // milliseconds
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Use reflection to read the private field that stores the value
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        // Assert: the internal field must reflect the value supplied to the setter
        assertEquals("acceptConnectionTimeout should be set to the value passed to the setter",
                     expectedTimeout, actualTimeout);
    }
}
