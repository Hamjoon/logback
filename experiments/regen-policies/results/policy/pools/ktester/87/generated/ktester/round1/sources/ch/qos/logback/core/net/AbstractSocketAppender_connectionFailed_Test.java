package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketException;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_connectionFailed_Test {

    private TestAppender appender;

    @Mock
    private SocketConnector mockConnector;

    /**
     * Concrete implementation of the abstract class used only for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        /**
         * Captured message from the overridden {@code addInfo} method.
         */
        String lastInfoMessage;

        TestAppender() {
            // uses default QueueFactory and ObjectWriterFactory
            super();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        @Override
        protected void append(Object event) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // capture the message instead of delegating to the real implementation
            this.lastInfoMessage = msg;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the captured message to avoid cross‑test contamination.
        if (appender != null) {
            appender.lastInfoMessage = null;
        }
    }

    /* --------------------------------------------------------------
     * Helper to set the private {@code peerId} field via reflection.
     * -------------------------------------------------------------- */
    private void setPeerId(String peerId) {
        try {
            Field f = AbstractSocketAppender.class.getDeclaredField("peerId");
            f.setAccessible(true);
            f.set(appender, peerId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void connectionFailed_whenInterruptedException_logsConnectorInterrupted() {
        // GIVEN
        InterruptedException ex = new InterruptedException("thread interrupted");
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        assertEquals("connector interrupted", appender.lastInfoMessage);
    }

    @Test
    void connectionFailed_whenConnectException_logsConnectionRefused() {
        // GIVEN
        ConnectException ex = new ConnectException();
        // WHEN
        appender.connectionFailed(mockConnector, ex);
        // THEN
        // The message is built as: peerId + "connection refused".
        // peerId is null by default, so we expect the suffix "connection refused".
        assertNotNull(appender.lastInfoMessage);
        assertTrue(appender.lastInfoMessage.endsWith("connection refused"), "Message should end with \"connection refused\": " + appender.lastInfoMessage);
    }

    @Test
    void connectionFailed_whenOtherException_logsExceptionToString() {
        // GIVEN
        IOException ex = new IOException("boom");
        // WHEN
        appender.connectionFailed(mockConnector, ex);
        // THEN
        assertNotNull(appender.lastInfoMessage);
        // The message should contain the exception's toString representation.
        assertTrue(appender.lastInfoMessage.contains(ex.toString()), "Message should contain exception toString: " + appender.lastInfoMessage);
    }

    /* ---------------------------  CONNECT EXCEPTION  --------------------------- */
    @Test
    void connectionFailed_whenConnectException_peerIdNull_logsNullConnectionRefused() {
        // GIVEN
        ConnectException ex = new ConnectException("refused");
        // peerId stays null (default)
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        assertNotNull(appender.lastInfoMessage);
        // Expected: "nullconnection refused"
        assertEquals("nullconnection refused", appender.lastInfoMessage);
    }

    @Test
    void connectionFailed_whenConnectException_peerIdSet_logsPeerIdConnectionRefused() {
        // GIVEN
        ConnectException ex = new ConnectException("refused");
        setPeerId("myPeerId");
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        assertEquals("myPeerIdconnection refused", appender.lastInfoMessage);
    }

    /* ---------------------------  OTHER EXCEPTIONS  --------------------------- */
    @Test
    void connectionFailed_whenIOException_peerIdNull_logsExceptionToString() {
        // GIVEN
        IOException ex = new IOException("IO error");
        // peerId is null
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        assertNotNull(appender.lastInfoMessage);
        assertEquals("nulljava.io.IOException: IO error", appender.lastInfoMessage);
    }

    @Test
    void connectionFailed_whenIllegalArgumentException_peerIdSet_logsPeerIdAndException() {
        // GIVEN
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        setPeerId("myPeerId");
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        assertEquals("myPeerIdjava.lang.IllegalArgumentException: bad arg", appender.lastInfoMessage);
    }

    /* ---------------------------  NULL EXCEPTION  --------------------------- */
    @Test
    void connectionFailed_whenNullException_peerIdNull_logsNullNull() {
        // GIVEN
        // explicit null
        Exception ex = null;
        // peerId is null
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        assertEquals("nullnull", appender.lastInfoMessage);
    }

    @Test
    void connectionFailed_whenNullException_peerIdSet_logsPeerIdNull() {
        // GIVEN
        Exception ex = null;
        setPeerId("myPeerId");
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        assertEquals("myPeerIdnull", appender.lastInfoMessage);
    }

    /* ---------------------------  CONNECTOR PARAMETER IGNORED  --------------------------- */
    @Test
    void connectionFailed_withNonNullConnector_otherException_peerIdNull_ignoresConnector() {
        // GIVEN
        IOException ex = new IOException("IO error");
        // peerId is null, connector is a mock (non‑null)
        // WHEN
        appender.connectionFailed(mockConnector, ex);
        // THEN
        assertEquals("nulljava.io.IOException: IO error", appender.lastInfoMessage);
    }

    @Test
    void connectionFailed_withNonNullConnector_otherException_peerIdSet_ignoresConnector() {
        // GIVEN
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        setPeerId("myPeerId");
        // WHEN
        appender.connectionFailed(mockConnector, ex);
        // THEN
        assertEquals("myPeerIdjava.lang.IllegalArgumentException: bad arg", appender.lastInfoMessage);
    }

    /* ---------------------------  EMPTY PEER ID  --------------------------- */
    @Test
    void connectionFailed_whenPeerIdEmpty_andIOException_logsOnlyExceptionToString() {
        // GIVEN
        IOException ex = new IOException("IO error");
        // empty string
        setPeerId("");
        // WHEN
        appender.connectionFailed(null, ex);
        // THEN
        // Concatenation of empty string with exception's toString yields just the exception string.
        assertEquals("java.io.IOException: IO error", appender.lastInfoMessage);
    }
}
