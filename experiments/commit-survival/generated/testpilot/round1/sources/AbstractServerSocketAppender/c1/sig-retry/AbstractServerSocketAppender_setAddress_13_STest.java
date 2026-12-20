package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_STest {

    /**
     * Verifies that {@code setAddress(String)} correctly parses a host/port
     * specification and stores the values in the private {@code remoteHost}
     * and {@code port} fields. The test also checks that a {@code null}
     * address leaves the fields unchanged.
     */
    @Test
    public void testSetAddress() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract class.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // Act – set a valid address.
        // -----------------------------------------------------------------
        appender.setAddress("127.0.0.1:9999");

        // -----------------------------------------------------------------
        // Assert – the private fields must contain the parsed values.
        // -----------------------------------------------------------------
        Field hostField = AbstractServerSocketAppender.class.getDeclaredField("remoteHost");
        hostField.setAccessible(true);
        String host = (String) hostField.get(appender);
        assertEquals("127.0.0.1", host);

        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int port = (int) portField.get(appender);
        assertEquals(9999, port);

        // -----------------------------------------------------------------
        // Act – set a null address (should leave the fields unchanged).
        // -----------------------------------------------------------------
        appender.setAddress(null);

        // -----------------------------------------------------------------
        // Assert – values must stay the same.
        // -----------------------------------------------------------------
        assertEquals("127.0.0.1", hostField.get(appender));
        assertEquals(9999, portField.get(appender));
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for testing.
        }

        @Override
        protected void stopServer() {
            // No‑op for testing.
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing.
        }

        /**
         * The abstract {@code getPST()} method required by
         * {@link AbstractServerSocketAppender}. For the purpose of this test
         * a {@code null} implementation is sufficient.
         */
        @Override
        protected ProtocolServerTransport getPST() {
            return null;
        }
    }
}
