package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_append_5_STest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a concrete appender with a known transformer and output stream
        TestAppender appender = new TestAppender();

        // Act: invoke the protected append(E) method via reflection
        Method appendMethod = AbstractServerSocketAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        String payload = "hello world";
        appendMethod.invoke(appender, payload);

        // Assert: the payload was transformed to bytes and written to the output stream
        assertArrayEquals(payload.getBytes(StandardCharsets.UTF_8), appender.getWrittenBytes());
    }

    /**
     * Minimal concrete implementation of AbstractServerSocketAppender that
     * supplies a simple PreSerializationTransformer (String → byte[]) and
     * a ByteArrayOutputStream to capture written data.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        private final PreSerializationTransformer<String> transformer = new PreSerializationTransformer<String>() {
            @Override
            public byte[] transform(String event) {
                // Use UTF‑8 encoding to match the test expectations
                return event.getBytes(StandardCharsets.UTF_8);
            }
        };

        // -----------------------------------------------------------------
        // AbstractServerSocketAppender requires concrete implementations of
        // the following abstract members.
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public ServerSocketFactory getServerSocketFactory() {
            return ServerSocketFactory.getDefault();
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return transformer;
        }

        @Override
        protected OutputStream getOutputStream() {
            return baos;
        }

        // Helper for the test to retrieve what was written
        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }
    }
}
