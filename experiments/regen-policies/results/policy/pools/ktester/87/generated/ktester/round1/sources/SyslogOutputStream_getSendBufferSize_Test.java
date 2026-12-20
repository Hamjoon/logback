package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_getSendBufferSize_Test {

    private static final String HOST = "localhost";

    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @Mock
    private DatagramSocket mockDatagramSocket;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a real instance – the constructor creates a real DatagramSocket,
        // which we will replace with the mock or a custom real socket.
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the real socket (if still present) is closed to avoid resource leaks.
        try {
            syslogOutputStream.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Helper that injects the mocked {@link DatagramSocket} into the private
     * {@code ds} field of {@link SyslogOutputStream} using reflection.
     */
    private void injectMockSocket() throws Exception {
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, mockDatagramSocket);
    }

    /**
     * Injects the provided {@link DatagramSocket} (mock or real) into the private {@code ds} field.
     */
    private void injectSocket(DatagramSocket socket) throws Exception {
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, socket);
    }

    @Test
    void getSendBufferSize_returnsUnderlyingSocketValue() throws Exception {
        // GIVEN
        int expectedSize = 8192;
        when(mockDatagramSocket.getSendBufferSize()).thenReturn(expectedSize);
        injectSocket(mockDatagramSocket);
        // WHEN
        int actualSize = syslogOutputStream.getSendBufferSize();
        // THEN
        assertEquals(expectedSize, actualSize, "SyslogOutputStream should return the send buffer size provided by the underlying DatagramSocket");
        verify(mockDatagramSocket, times(1)).getSendBufferSize();
    }

    @Test
    void getSendBufferSize_propagatesSocketException() throws Exception {
        // GIVEN
        SocketException socketException = new SocketException("simulated failure");
        when(mockDatagramSocket.getSendBufferSize()).thenThrow(socketException);
        injectSocket(mockDatagramSocket);
        // WHEN / THEN
        SocketException thrown = assertThrows(SocketException.class, () -> syslogOutputStream.getSendBufferSize(), "Expected getSendBufferSize() to propagate SocketException from DatagramSocket");
        assertSame(socketException, thrown, "The thrown exception should be the same instance configured on the mock");
        verify(mockDatagramSocket, times(1)).getSendBufferSize();
    }

    /**
     * Normal operation – verifies that the method returns the exact value
     * reported by the underlying socket for a variety of legitimate sizes.
     */
    @ParameterizedTest(name = "send buffer size = {0}")
    @CsvSource({ "1024", "65535" })
    void getSendBufferSize_returnsConfiguredSize(int configuredSize) throws Exception {
        // Create a real DatagramSocket and set the desired buffer size.
        DatagramSocket realSocket = new DatagramSocket();
        realSocket.setSendBufferSize(configuredSize);
        // Determine the *actual* size the OS accepted.
        int actualSocketSize = realSocket.getSendBufferSize();
        // Inject the real socket.
        injectSocket(realSocket);
        // The method should return the same size the socket reports.
        int actual = syslogOutputStream.getSendBufferSize();
        assertEquals(actualSocketSize, actual, "SyslogOutputStream should return the size reported by the underlying DatagramSocket");
        realSocket.close();
    }

    /**
     * Null {@code ds} handling – the internal socket is deliberately set to
     * {@code null}. The method dereferences the field, so a {@link NullPointerException}
     * is expected.
     */
    @Test
    void getSendBufferSize_throwsWhenDatagramSocketIsNull() throws Exception {
        // Force ds to null.
        injectSocket(null);
        // Expect NPE.
        assertThrows(NullPointerException.class, () -> syslogOutputStream.getSendBufferSize(), "When ds is null, getSendBufferSize() should throw NullPointerException");
    }

    /**
     * Custom send buffer size – verifies that a socket whose buffer size is set
     * via {@code setSendBufferSize(2048)} is correctly reported.
     */
    @Test
    void getSendBufferSize_customSize2048() throws Exception {
        DatagramSocket realSocket = new DatagramSocket();
        realSocket.setSendBufferSize(2048);
        int actualSocketSize = realSocket.getSendBufferSize();
        injectSocket(realSocket);
        int actual = syslogOutputStream.getSendBufferSize();
        assertEquals(actualSocketSize, actual, "The method must return the send buffer size actually configured on the socket");
        realSocket.close();
    }

    /**
     * Zero send buffer size – some environments allow a size of {@code 0}.
     * The test confirms that the exact value returned by the socket is propagated.
     */
    @Test
    void getSendBufferSize_zeroSize() throws Exception {
        when(mockDatagramSocket.getSendBufferSize()).thenReturn(0);
        injectSocket(mockDatagramSocket);
        int actual = syslogOutputStream.getSendBufferSize();
        assertEquals(0, actual, "When the underlying socket reports a size of 0, getSendBufferSize() should return 0");
    }

    /**
     * Multiple consecutive calls – ensures that repeated invocations are
     * idempotent and return a consistent value.
     */
    @Test
    void getSendBufferSize_multipleConsecutiveCalls() throws Exception {
        DatagramSocket realSocket = new DatagramSocket();
        realSocket.setSendBufferSize(4096);
        int actualSocketSize = realSocket.getSendBufferSize();
        injectSocket(realSocket);
        int first = syslogOutputStream.getSendBufferSize();
        int second = syslogOutputStream.getSendBufferSize();
        assertEquals(actualSocketSize, first, "First call should return the configured size");
        assertEquals(actualSocketSize, second, "Second call should return the same size");
        assertEquals(first, second, "Both calls must be consistent");
        realSocket.close();
    }

    /**
     * Socket closed after first successful call – after a successful read,
     * the underlying socket is closed; a subsequent call must propagate a
     * {@link SocketException}.
     */
    @Test
    void getSendBufferSize_socketClosedAfterFirstCall() throws Exception {
        DatagramSocket realSocket = new DatagramSocket();
        realSocket.setSendBufferSize(1234);
        int actualSocketSize = realSocket.getSendBufferSize();
        injectSocket(realSocket);
        // First call succeeds.
        assertEquals(actualSocketSize, syslogOutputStream.getSendBufferSize(), "First call should succeed with the size reported by the socket");
        // Close the underlying socket.
        realSocket.close();
        // Second call should now throw SocketException.
        assertThrows(SocketException.class, () -> syslogOutputStream.getSendBufferSize(), "After the socket is closed, getSendBufferSize() must propagate SocketException");
    }

    /**
     * Unchecked exception propagation – a custom mock throws a {@link RuntimeException}
     * which must be propagated unchanged.
     */
    @Test
    void getSendBufferSize_propagatesRuntimeException() throws Exception {
        RuntimeException runtimeException = new RuntimeException("unchecked failure");
        when(mockDatagramSocket.getSendBufferSize()).thenThrow(runtimeException);
        injectSocket(mockDatagramSocket);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> syslogOutputStream.getSendBufferSize(), "RuntimeException from the underlying socket must propagate");
        assertSame(runtimeException, thrown, "The same RuntimeException instance should be re‑thrown");
    }
}
