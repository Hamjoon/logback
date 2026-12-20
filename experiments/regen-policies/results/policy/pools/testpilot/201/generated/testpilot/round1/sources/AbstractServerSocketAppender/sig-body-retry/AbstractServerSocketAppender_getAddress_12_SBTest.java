package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for test
        }

        @Override
        protected void stopServer() {
            // No‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * The abstract {@code getPST()} method (returning the underlying
         * {@link ServerSocket}) must be implemented even though the test does
         * not use it. Returning {@code null} is sufficient for the purpose of
         * this unit test.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }
    }

    @Test
    public void testGetAddress() {
        // Arrange
        TestAppender appender = new TestAppender();
        String expectedAddress = "192.168.1.100";

        // Act
        appender.setAddress(expectedAddress);
        String actualAddress = appender.getAddress();

        // Assert
        assertEquals(
                "The address returned by getAddress() should match the value set via setAddress()",
                expectedAddress,
                actualAddress);
    }
}
