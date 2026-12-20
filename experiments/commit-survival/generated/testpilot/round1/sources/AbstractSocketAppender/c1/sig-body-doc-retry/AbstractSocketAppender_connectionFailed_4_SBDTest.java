package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ConnectException;
import java.net.InetAddress;

/**
 * Tests for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
 */
public class AbstractSocketAppender_connectionFailed_4_SBDTest {

    @Test
    public void testConnectionFailed() throws Exception {
        // ---------- 1. InterruptedException ----------
        TestAppender appInterrupted = Mockito.spy(new TestAppender());
        setPeerId(appInterrupted, "peer-");
        Exception interrupted = new InterruptedException();
        // the connector argument is not used inside the method for the tested behaviour,
        // therefore we can safely pass {@code null}
        appInterrupted.connectionFailed(null, interrupted);
        Mockito.verify(appInterrupted).addInfo("connector interrupted");

        // ---------- 2. ConnectException ----------
        TestAppender appConnect = Mockito.spy(new TestAppender());
        setPeerId(appConnect, "peer-");
        Exception connectEx = new ConnectException();
        appConnect.connectionFailed(null, connectEx);
        Mockito.verify(appConnect).addInfo("peer-connection refused");

        // ---------- 3. Generic Exception ----------
        TestAppender appGeneric = Mockito.spy(new TestAppender());
        setPeerId(appGeneric, "peer-");
        Exception generic = new Exception("boom");
        appGeneric.connectionFailed(null, generic);
        Mockito.verify(appGeneric).addInfo("peer-" + generic);
    }

    /**
     * Utility that uses reflection to set the private {@code peerId} field of
     * {@link AbstractSocketAppender}. This is required because the field is
     * declared {@code private} in the production code.
     */
    private static void setPeerId(AbstractSocketAppender<?> appender, String value) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField("peerId");
        f.setAccessible(true);
        f.set(appender, value);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public String getRemoteHostName() {
            return "localhost";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        /**
         * The abstract {@code getPST()} method from {@link AbstractSocketAppender}
         * is not needed for the behaviour under test, therefore we return {@code null}.
         */
        @Override
        protected Object getPST() {
            return null;
        }
    }
}
