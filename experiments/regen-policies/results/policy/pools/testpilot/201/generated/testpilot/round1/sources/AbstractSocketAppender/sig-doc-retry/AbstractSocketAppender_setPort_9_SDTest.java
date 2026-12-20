package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_SDTest {

    // Minimal concrete subclass of the abstract class under test
    private static class ConcreteSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the object to be instantiable for the test
        }

        // The abstract method that AbstractSocketAppender declares.
        // For the purpose of this test we can simply return null.
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testSetPort() throws Exception {
        // Arrange
        ConcreteSocketAppender appender = new ConcreteSocketAppender();
        int expectedPort = 12345;

        // Act
        appender.setPort(expectedPort);

        // Assert – use reflection to read the private 'port' field
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = portField.getInt(appender);

        assertEquals("The port set via setPort(int) should be stored correctly",
                     expectedPort, actualPort);
    }
}
