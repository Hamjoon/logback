package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that satisfies all abstract members required for the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in getInetAddress()
        }

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // Not needed for the getInetAddress() test.
            return null;
        }

        /**
         * The original abstract class declares an abstract {@code getPST()} method.
         * The concrete type is {@link PatternLayout}, so we simply return {@code null}
         * for the purposes of this test.
         */
        @Override
        protected PatternLayout getPST() {
            return null;
        }

        /**
         * Helper that mirrors the (non‑public) {@code remoteHost} property of the
         * superclass.  The field is set via reflection so the test works regardless
         * of its visibility (private, protected or package‑private).
         */
        public void setRemoteHost(String host) {
            try {
                Field f = AbstractServerSocketAppender.class.getDeclaredField("remoteHost");
                f.setAccessible(true);
                f.set(this, host);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set remoteHost via reflection", e);
            }
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // Scenario 1: remoteHost explicitly set to a known address.
        appender.setRemoteHost("127.0.0.1");
        InetAddress addressFromRemoteHost = appender.getInetAddress();
        assertEquals(InetAddress.getByName("127.0.0.1"), addressFromRemoteHost);

        // Scenario 2: remoteHost not set (null) – should fall back to the local host.
        appender.setRemoteHost(null);
        InetAddress addressFromLocalHost = appender.getInetAddress();
        assertEquals(InetAddress.getLocalHost(), addressFromLocalHost);
    }
}
