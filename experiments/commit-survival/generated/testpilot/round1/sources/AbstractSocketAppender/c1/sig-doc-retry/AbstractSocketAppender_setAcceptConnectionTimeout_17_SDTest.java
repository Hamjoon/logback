package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

// The test class verifies that the setter for the private field
// `acceptConnectionTimeout` correctly updates the field value.
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SDTest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    // All abstract methods are overridden with simple stubs so that the class can be instantiated.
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

        // AbstractSocketAppender defines an abstract method `getPST()` that must be implemented.
        // For the purpose of this test a simple stub returning null is sufficient.
        @Override
        protected SocketConnector getPST() {
            return null;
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
        assertEquals(
                "The acceptConnectionTimeout field should be updated by the setter",
                expectedTimeout,
                actualTimeout
        );
    }
}
