package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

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
            protected String getRemoteHost() {
                return "localhost";
            }

            @Override
            protected int getPort() {
                return 0;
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
        // set a deterministic peerId – the field is protected, so we can assign it directly
        realAppender.peerId = "peer-";
        AbstractSocketAppender<Object> appender = Mockito.spy(realAppender);

        // --------------------------------------------------------------------
        // 3. Mock a SocketConnector – its actual behaviour is irrelevant for this
        //    test, only its identity is needed.
        // --------------------------------------------------------------------
        AbstractSocketAppender.SocketConnector mockConnector =
                Mockito.mock(AbstractSocketAppender.SocketConnector.class);

        // --------------------------------------------------------------------
        // 4. 1st scenario: InterruptedException → "connector interrupted"
        // --------------------------------------------------------------------
        appender.connectionFailed(mockConnector, new InterruptedException("interrupted"));
        Mockito.verify(appender, Mockito.times(1)).addInfo("connector interrupted");
        Mockito.reset(appender);

        // --------------------------------------------------------------------
        // 5. 2nd scenario: ConnectException → peerId + "connection refused"
        // --------------------------------------------------------------------
        appender.connectionFailed(mockConnector, new ConnectException("refused"));
        Mockito.verify(appender, Mockito.times(1)).addInfo("peer-connection refused");
        Mockito.reset(appender);

        // --------------------------------------------------------------------
        // 6. 3rd scenario: any other Exception → peerId + ex.toString()
        // --------------------------------------------------------------------
        RuntimeException otherEx = new RuntimeException("boom");
        appender.connectionFailed(mockConnector, otherEx);
        String expected = "peer-" + otherEx.toString(); // "peer-java.lang.RuntimeException: boom"
        Mockito.verify(appender, Mockito.times(1)).addInfo(expected);
    }
}
