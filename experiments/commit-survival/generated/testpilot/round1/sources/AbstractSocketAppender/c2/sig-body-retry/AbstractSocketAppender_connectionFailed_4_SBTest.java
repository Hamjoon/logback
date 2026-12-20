package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ConnectException;

/**
 * Tests for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
 */
public class AbstractSocketAppender_connectionFailed_4_SBTest {

    /**
     * Verifies that {@code connectionFailed} logs the correct message for the three
     * different exception types it handles: {@link InterruptedException},
     * {@link ConnectException} and any other {@link Exception}.
     */
    @Test
    public void testConnectionFailed() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete subclass of AbstractSocketAppender that can be
        //    instantiated.  The abstract methods are given dummy implementations.
        // --------------------------------------------------------------------
        class TestAppender extends AbstractSocketAppender<Object> {
            @Override
            public String getRemoteHost() {
                return "localhost";
            }

            @Override
            public int getPort() {
                return 0;
            }

            /**
             * The original abstract method in {@link AbstractSocketAppender}
             * is called {@code getPST()}.  Its concrete purpose is irrelevant for
             * this test, therefore we simply return {@code null}.
             */
            @Override
            public Object getPST() {
                return null;
            }

            @Override
            public void start() {
                // no‑op for the test
            }

            @Override
            public void stop() {
                // no‑op for the test
            }
        }

        // --------------------------------------------------------------------
        // 2. Spy on the concrete appender so that we can verify calls to the
        //    protected addInfo(String) method (inherited from ContextAwareBase).
        // --------------------------------------------------------------------
        TestAppender realAppender = new TestAppender();

        // The field {@code peerId} is private in AbstractSocketAppender.
        // Use reflection to give it a deterministic value.
        Field peerIdField = AbstractSocketAppender.class.getDeclaredField("peerId");
        peerIdField.setAccessible(true);
        peerIdField.set(realAppender, "peer-");

        AbstractSocketAppender<Object> appender = Mockito.spy(realAppender);

        // --------------------------------------------------------------------
        // 3. The connector argument is not used by the implementation of
        //    {@code connectionFailed} other than being part of the method
        //    signature, so we can safely pass {@code null}.
        // --------------------------------------------------------------------
        AbstractSocketAppender.SocketConnector dummyConnector = null;

        // --------------------------------------------------------------------
        // 4. 1st scenario: InterruptedException → "connector interrupted"
        // --------------------------------------------------------------------
        appender.connectionFailed(dummyConnector, new InterruptedException("interrupted"));
        Mockito.verify(appender, Mockito.times(1)).addInfo("connector interrupted");
        Mockito.reset(appender);

        // --------------------------------------------------------------------
        // 5. 2nd scenario: ConnectException → peerId + "connection refused"
        // --------------------------------------------------------------------
        appender.connectionFailed(dummyConnector, new ConnectException("refused"));
        Mockito.verify(appender, Mockito.times(1)).addInfo("peer-connection refused");
        Mockito.reset(appender);

        // --------------------------------------------------------------------
        // 6. 3rd scenario: any other Exception → peerId + ex.toString()
        // --------------------------------------------------------------------
        RuntimeException otherEx = new RuntimeException("boom");
        appender.connectionFailed(dummyConnector, otherEx);
        String expected = "peer-" + otherEx.toString(); // "peer-java.lang.RuntimeException: boom"
        Mockito.verify(appender, Mockito.times(1)).addInfo(expected);
    }
}
