package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SDTest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Arrange
        TestSocketAppender appender = new TestSocketAppender();
        int expectedTimeout = 7_500; // milliseconds

        // Act
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Use reflection to read the private field that stores the timeout
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        // Assert
        assertEquals("The acceptConnectionTimeout field should be updated by the setter",
                expectedTimeout, actualTimeout);
    }
}
