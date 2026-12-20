package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable
        }

        // Implement the remaining abstract method required by AbstractServerSocketAppender
        @Override
        protected ServerSocket getPST() {
            // For the purpose of this test the actual ServerSocket is irrelevant
            return null;
        }
    }

    @Test
    public void testGetPort() {
        // Arrange: create the concrete appender and set a known port value
        TestAppender appender = new TestAppender();
        int expectedPort = 54321;
        appender.setPort(expectedPort);

        // Act: retrieve the port via the method under test
        int actualPort = appender.getPort();

        // Assert: the returned port must match the value that was set
        assertEquals(
                "The getPort() method should return the port that was configured via setPort()",
                expectedPort,
                actualPort);
    }
}
