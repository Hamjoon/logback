package ch.qos.logback.core.net;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ConnectException;
import java.util.stream.Stream;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_connectionFailed_Test {

    /**
     * Spy of the concrete appender so that we can verify calls to the protected {@code addInfo}.
     */
    private TestSocketAppender appenderSpy;

    /**
     * Mocked connector – its behaviour is irrelevant for the method under test.
     */
    @Mock
    private SocketConnector mockConnector;

    /**
     * Identifier of the remote peer.  It may be {@code null}; the tests expect the literal
     * string {@code "null"} to be used in that case.
     */
    protected String peerId;

    /**
     * Concrete implementation used only for exercising the abstract class.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy on it so that protected methods are still callable
        // and verifiable.
        TestSocketAppender realAppender = new TestSocketAppender();
        appenderSpy = Mockito.spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appenderSpy != null) {
            appenderSpy.stop();
        }
    }

    /**
     * Provides a matrix of inputs and expected log messages.
     *
     * <ul>
     *   <li>InterruptedException – always logs the fixed string "connector interrupted".</li>
     *   <li>ConnectException – logs {@code peerId + "connection refused"}.</li>
     *   <li>Any other exception – logs {@code peerId + ex.toString()}.</li>
     * </ul>
     *
     * The {@code peerId} field is set via reflection when a non‑null value is supplied.
     */
    private static Stream<Arguments> connectionFailedProvider() {
        return Stream.of(
                Arguments.of(new InterruptedException("test"), "connector interrupted", null),
                Arguments.of(new ConnectException("refused"), "nullconnection refused", null),
                Arguments.of(new ConnectException("refused"), "peer-123connection refused", "peer-123"),
                Arguments.of(new IOException("boom"), "nulljava.io.IOException: boom", null),
                Arguments.of(new IOException("boom"), "myPeerjava.io.IOException: boom", "myPeer")
        );
    }

    @Test
    void connectionFailed_whenInterruptedException_logsConnectorInterrupted() {
        // GIVEN
        InterruptedException ex = new InterruptedException();
        // WHEN
        appenderSpy.connectionFailed(mockConnector, ex);
        // THEN
        verify(appenderSpy).addInfo("connector interrupted");
    }

    @Test
    void connectionFailed_whenConnectException_logsConnectionRefused() {
        // GIVEN
        ConnectException ex = new ConnectException("refused");
        // WHEN
        appenderSpy.connectionFailed(mockConnector, ex);
        // THEN
        // peerId is null (no setter), so the message starts with "null".
        verify(appenderSpy).addInfo("nullconnection refused");
    }

    @Test
    void connectionFailed_whenOtherException_logsExceptionMessage() {
        // GIVEN
        IOException ex = new IOException("boom");
        // WHEN
        appenderSpy.connectionFailed(mockConnector, ex);
        // THEN
        // Expected format: "null" + exception.toString()
        verify(appenderSpy).addInfo("null" + ex);
    }

    @ParameterizedTest(name = "[{index}] ex={0}, peerId={2}")
    @MethodSource("connectionFailedProvider")
    void connectionFailed_logsCorrectMessage(Exception ex, String expectedMessage, String peerId) throws Exception {
        // -------------------------------------------------
        // GIVEN – set the private peerId field when required
        // -------------------------------------------------
        if (peerId != null) {
            Field peerIdField = AbstractSocketAppender.class.getDeclaredField("peerId");
            peerIdField.setAccessible(true);
            peerIdField.set(appenderSpy, peerId);
        }
        // -------------------------------------------------
        // WHEN – invoke the method under test
        // -------------------------------------------------
        appenderSpy.connectionFailed(mockConnector, ex);
        // -------------------------------------------------
        // THEN – capture the argument passed to addInfo and assert
        // -------------------------------------------------
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(appenderSpy, times(1)).addInfo(captor.capture());
        assertEquals(expectedMessage, captor.getValue(), "Logged message does not match the expected format.");
        // No other interactions with the spy should have happened.
        verifyNoMoreInteractions(appenderSpy);
    }

    @Test
    void connectionFailed_whenConnectException_logsConnectionRefused_withNullPeerId() throws Exception {
        connectionFailed_logsCorrectMessage(new ConnectException("refused"), "nullconnection refused", null);
    }
}