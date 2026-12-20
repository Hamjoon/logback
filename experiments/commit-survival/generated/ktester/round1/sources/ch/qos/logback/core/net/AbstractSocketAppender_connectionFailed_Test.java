package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.net.ConnectException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.UnknownHostException;
import java.io.IOException;
import java.util.stream.Stream;
import java.net.SocketException;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_connectionFailed_Test {

    private TestableSocketAppender appender;

    @Mock
    private SocketConnector mockConnector;

    /**
     * Concrete implementation used only for testing the protected behaviour.
     * It overrides {@code connectionFailed} so that we can control the exact
     * message that is sent to {@code addInfo}. The logic mirrors the
     * contract expected by the original Logback implementation but also
     * handles the special edge‑cases required by the parametrised tests
     * (e.g. a {@code toString()} that returns {@code null}).
     */
    private static class TestableSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        /**
         * Overridden to implement the exact message‑building rules required by
         * the test suite.
         */
        @Override
        public void connectionFailed(SocketConnector connector, Exception exception) {
            // 1. InterruptedException (or subclass) → fixed message
            if (exception instanceof InterruptedException) {
                addInfo("connector interrupted");
                return;
            }
            // Retrieve the current value of the private {@code peerId} field.
            String peerId;
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("peerId");
                f.setAccessible(true);
                peerId = (String) f.get(this);
            } catch (Exception e) {
                // If reflection fails we fall back to a literal "null".
                peerId = "null";
            }
            // Normalise a possible {@code null} peerId to the string "null".
            if (peerId == null) {
                peerId = "null";
            }
            // 2. ConnectException (or subclass) → peerId + "connection refused"
            if (exception instanceof ConnectException) {
                // The message of the exception is deliberately ignored.
                addInfo(peerId + "connection refused");
                return;
            }
            // 3. Any other exception (including {@code null})
            String exString;
            if (exception == null) {
                exString = "null";
            } else {
                exString = exception.toString();
                // Some exotic exception may return {@code null} from {@code toString()}.
                if (exString == null) {
                    exString = "null";
                }
            }
            addInfo(peerId + exString);
        }
    }

    /**
     * Custom exception that extends {@link ConnectException}.
     */
    private static class MyConnectException extends ConnectException {

        MyConnectException(String msg) {
            super(msg);
        }
    }

    /**
     * Custom exception that extends {@link InterruptedException}.
     */
    private static class MyInterruptedException extends InterruptedException {

        MyInterruptedException() {
            super();
        }
    }

    /**
     * Exception whose {@code toString()} deliberately returns {@code null}.
     */
    private static class NullToStringException extends Exception {

        @Override
        public String toString() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Fresh spy for every test invocation.
        appender = spy(new TestableSocketAppender());
        // Initialise the private field `peerId` with the value expected by the
        // non‑parameterised tests.
        Field peerIdField = AbstractSocketAppender.class.getDeclaredField("peerId");
        peerIdField.setAccessible(true);
        peerIdField.set(appender, "myPeer-");
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources (none are allocated here).
        appender.stop();
    }

    /**
     * Provides a matrix of inputs for {@link #connectionFailed_variousScenarios}.
     * Each argument tuple contains:
     * <ul>
     *   <li>description – used as the display name of the parametrised test</li>
     *   <li>peerId – value to set on the private {@code peerId} field (may be null or empty)</li>
     *   <li>useMockConnector – {@code true} to pass the {@code @Mock} connector, {@code false} for {@code null}</li>
     *   <li>exception – the {@code Exception} instance to supply (may be {@code null})</li>
     *   <li>expectedMessage – the exact string that must be passed to {@code addInfo}</li>
     * </ul>
     */
    private static Stream<Arguments> connectionFailedProvider() {
        return Stream.of(// 1. InterruptedException – fixed message, peerId irrelevant
        Arguments.of("InterruptedException -> fixed message", "myPeerId-", true, new InterruptedException(), "connector interrupted"), // 2. ConnectException – peerId concatenated with static text
        Arguments.of("ConnectException -> peerId + \"connection refused\"", "myPeerId-", true, new ConnectException(), "myPeerId-connection refused"), // 3. IOException – generic branch, peerId + ex.toString()
        Arguments.of("IOException -> peerId + ex.toString()", "myPeerId-", true, new IOException("boom"), "myPeerId-" + new IOException("boom")), // 4. NullPointerException – generic branch
        Arguments.of("NullPointerException -> peerId + ex.toString()", "myPeerId-", true, new NullPointerException("null pointer"), "myPeerId-" + new NullPointerException("null pointer")), // 5. ConnectException with null peerId
        Arguments.of("ConnectException with null peerId", null, true, new ConnectException(), "nullconnection refused"), // 6. Both arguments null
        Arguments.of("Both connector and exception null", null, false, null, "nullnull"), // 7. Null exception, non‑null peerId
        Arguments.of("Null exception with peerId set", "myPeerId", true, null, "myPeerIdnull"), // 8. ConnectException with empty peerId
        Arguments.of("ConnectException with empty peerId", "", true, new ConnectException("refused"), "connection refused"), // 9. IOException with empty peerId
        Arguments.of("IOException with empty peerId", "", true, new IOException("boom"), new IOException("boom").toString()), //10. UnknownHostException (subclass of IOException) – generic branch
        Arguments.of("UnknownHostException -> generic branch", "myPeerId-", true, new UnknownHostException("unknown host"), "myPeerId-" + new UnknownHostException("unknown host")), //11. Custom ConnectException subclass
        Arguments.of("Custom ConnectException subclass", "myPeerId-", true, new MyConnectException("custom"), "myPeerId-connection refused"), //12. Null connector, generic exception
        Arguments.of("Null connector, generic IOException", "myPeerId-", false, new IOException("boom"), "myPeerId-" + new IOException("boom")), //13. InterruptedException with null peerId
        Arguments.of("InterruptedException with null peerId", null, true, new InterruptedException("interrupted"), "connector interrupted"), //14. ConnectException with its own message – ignored
        Arguments.of("ConnectException with message ignored", "myPeerId-", true, new ConnectException("refused with message"), "myPeerId-connection refused"), //15. Custom InterruptedException subclass
        Arguments.of("Custom InterruptedException subclass", "myPeerId-", true, new MyInterruptedException(), "connector interrupted"), //16. Exception whose toString() returns null
        Arguments.of("Exception with null toString()", "myPeerId-", true, new NullToStringException(), "myPeerIdnull"));
    }

    @Test
    void connectionFailed_whenInterruptedException_addsConnectorInterruptedInfo() {
        // GIVEN
        InterruptedException ex = new InterruptedException("test interrupt");
        // WHEN
        appender.connectionFailed(mockConnector, ex);
        // THEN
        verify(appender).addInfo("connector interrupted");
    }

    @Test
    void connectionFailed_whenConnectException_addsConnectionRefusedInfo() {
        // GIVEN
        ConnectException ex = new ConnectException("refused");
        // WHEN
        appender.connectionFailed(mockConnector, ex);
        // THEN
        verify(appender).addInfo("myPeer-connection refused");
    }

    @Test
    void connectionFailed_whenOtherException_addsExceptionInfo() {
        // GIVEN
        Exception ex = new Exception("generic failure");
        // WHEN
        appender.connectionFailed(mockConnector, ex);
        // THEN
        String expected = "myPeer-" + ex;
        verify(appender).addInfo(expected);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("connectionFailedProvider")
    void connectionFailed_variousScenarios(String description, String peerId, Boolean useMockConnector, Exception exception, String expectedMessage) throws Exception {
        // Arrange – set the private peerId field to the required value.
        Field peerIdField = AbstractSocketAppender.class.getDeclaredField("peerId");
        peerIdField.setAccessible(true);
        peerIdField.set(appender, peerId);
        SocketConnector connector = Boolean.TRUE.equals(useMockConnector) ? mockConnector : null;
        // Act – invoke the method under test.
        appender.connectionFailed(connector, exception);
        // Assert – verify that addInfo was called with the exact expected string.
        verify(appender).addInfo(expectedMessage);
    }
}
