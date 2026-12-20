package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides
     * no‑op implementations for the abstract methods. It also exposes a
     * {@code setAddress} method so the test can inject a known value.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // expose a way to set the protected {@code address} field
        void setAddress(String address) {
            this.address = address;
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract members required by the
        // superclass. They are never exercised by this test, so they can
        // return dummy values.
        // -----------------------------------------------------------------
        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // Return a dummy server socket that will never be used.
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

        // The following methods are required by the generic type hierarchy.
        @Override
        protected void append(Object eventObject) {
            // No‑op for this test.
        }

        @Override
        public void start() {
            // No‑op for this test.
        }

        @Override
        public void stop() {
            // No‑op for this test.
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // No‑op for this test.
        }

        @Override
        public void setName(String name) {
            // No‑op for this test.
        }

        @Override
        public void setLayout(ch.qos.logback.core.Layout<Object> layout) {
            // No‑op for this test.
        }

        @Override
        public void setEncoder(ch.qos.logback.core.encoder.Encoder<Object> encoder) {
            // No‑op for this test.
        }

        @Override
        public void setLayout(ch.qos.logback.core.LayoutBase<Object> layout) {
            // No‑op for this test.
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<Object> pst) {
            // No‑op for this test.
        }
    }

    @Test
    public void testGetAddress() {
        // Arrange: create the concrete appender and inject a known address.
        TestAppender appender = new TestAppender();
        String expectedAddress = "localhost:8080";
        appender.setAddress(expectedAddress);

        // Act: retrieve the address via the method under test.
        String actualAddress = appender.getAddress();

        // Assert: the returned address matches the one we set.
        assertEquals("The address returned by getAddress() should match the injected value.",
                expectedAddress, actualAddress);
    }
}
