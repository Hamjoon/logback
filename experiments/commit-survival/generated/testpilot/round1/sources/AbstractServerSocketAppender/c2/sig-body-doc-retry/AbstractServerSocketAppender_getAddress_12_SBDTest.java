package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that supplies no‑op implementations for all abstract members.  The test
     * only needs the {@code setAddress}/{@code getAddress} behaviour, so the
     * other methods are stubbed out.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // -----------------------------------------------------------------
        // AbstractServerSocketAppender requires a number of abstract methods.
        // They are not exercised by this test, therefore they return dummy
        // values or do nothing.
        // -----------------------------------------------------------------
        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // A dummy server socket – it will never be used in the test.
            return new ServerSocket();
        }

        @Override
        protected String getRemoteHost(Socket socket) {
            return "dummyHost";
        }

        @Override
        protected String getRemotePort(Socket socket) {
            return "0";
        }

        @Override
        protected String getRemoteAddress(Socket socket) {
            return "0.0.0.0";
        }

        @Override
        protected String getRemoteSocketAddress(Socket socket) {
            return "0.0.0.0:0";
        }

        @Override
        protected String getRemoteHostName(Socket socket) {
            return "dummyHostName";
        }

        @Override
        protected String getRemotePortNumber(Socket socket) {
            return "0";
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for this test.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – the test does not log anything.
        }
    }

    @Test
    public void testGetAddress() {
        // Arrange: create the concrete appender and inject a known address.
        TestAppender appender = new TestAppender();
        String expectedAddress = "localhost:8080";

        // The superclass provides a public setter for the address field.
        appender.setAddress(expectedAddress);

        // Act: retrieve the address via the method under test.
        String actualAddress = appender.getAddress();

        // Assert: the returned address matches the one we set.
        assertEquals("The address returned by getAddress() should match the injected value.",
                expectedAddress, actualAddress);
    }
}
