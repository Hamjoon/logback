package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that supplies stub implementations for all abstract methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the class to be instantiable for the test.
        }

        @Override
        protected void startServer() {
            // No‑op – server start is irrelevant for this test.
        }

        @Override
        protected void stopServer() {
            // No‑op – server stop is irrelevant for this test.
        }

        /**
         * {@code AbstractServerSocketAppender} declares an abstract {@code getPST()}
         * method that returns its internal {@code ServerThread}.  For the purpose
         * of this unit test we can safely return {@code null}.
         */
        @Override
        protected ServerThread getPST() {
            return null;
        }
    }

    @Test
    public void testGetAddress() {
        TestAppender appender = new TestAppender();

        // By default the address should be null
        assertNull("Address should be null before it is set", appender.getAddress());

        // Set a specific address and verify that getAddress returns it
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        assertEquals("getAddress should return the value set via setAddress",
                     expected, appender.getAddress());
    }
}
