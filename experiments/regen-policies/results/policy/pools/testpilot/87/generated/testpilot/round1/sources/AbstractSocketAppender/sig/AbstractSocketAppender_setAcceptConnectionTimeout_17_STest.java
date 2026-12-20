package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setAcceptConnectionTimeout_17_STest {

    // Minimal concrete subclass of the abstract class under test
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Arrange: create the appender instance
        TestAppender appender = new TestAppender();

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
