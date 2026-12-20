package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.net.InetAddress;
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
        assertArrayEquals(payload.getBytes(), appender.getWrittenBytes());
    }

    /**
     * Minimal concrete implementation of AbstractServerSocketAppender that
     * supplies a simple PreSerializationTransformer (String → byte[]) and
     * a ByteArrayOutputStream to capture written data.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        TestAppender() {
            // Simple transformer: turn the string into its UTF‑8 byte representation
            this.pst = new PreSerializationTransformer<String>() {
                @Override
                public byte[] transform(String event) {
                    return event.getBytes();
                }
            };
            // Direct the appender to write into our in‑memory stream
            this.outputStream = baos;
        }

        // Required abstract members from ServerSocketAppender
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

        // Helper for the test to retrieve what was written
        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }
    }
}
