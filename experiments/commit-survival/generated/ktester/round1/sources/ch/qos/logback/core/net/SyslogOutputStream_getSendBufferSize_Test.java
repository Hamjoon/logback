package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.net.DatagramSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_getSendBufferSize_Test {

    private static final String LOCALHOST = "127.0.0.1";

    // typical syslog port, value does not matter for the test
    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a real SyslogOutputStream instance. The underlying DatagramSocket is created
        // internally by the constructor. No mocking is required because we only verify that
        // the wrapper forwards the call to the socket.
        syslogOutputStream = new SyslogOutputStream(LOCALHOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the stream (and its socket) are closed after each test to free the OS resources.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Helper that injects a mock {@link DatagramSocket} into the private {@code ds}
     * field of {@link SyslogOutputStream}.
     */
    private void injectDatagramSocket(DatagramSocket mockSocket) throws Exception {
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, mockSocket);
    }

    @Test
    void getSendBufferSize_returnsNonNegativeValue() throws SocketException {
        // GIVEN – a freshly created SyslogOutputStream (setup in @BeforeEach)
        // WHEN
        int sendBufferSize = syslogOutputStream.getSendBufferSize();
        // THEN
        // The underlying DatagramSocket should always report a non‑negative buffer size.
        // Exact value depends on the platform, but it must be >= 0.
        assertTrue(sendBufferSize >= 0, "Expected send buffer size to be non‑negative, but was " + sendBufferSize);
    }

    @Test
    void getSendBufferSize_isConsistentAcrossCalls() throws SocketException {
        // GIVEN – a SyslogOutputStream with an already queried buffer size
        int firstCall = syslogOutputStream.getSendBufferSize();
        // WHEN – we query again
        int secondCall = syslogOutputStream.getSendBufferSize();
        // THEN – the value should be stable for the lifetime of the socket
        assertEquals(firstCall, secondCall, "Send buffer size should remain constant for the same DatagramSocket instance");
    }

    /* --------------------------------------------------------------
     *  Normal / edge return‑value tests (positive, zero, negative)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] socket returns {0}")
    @CsvSource({ // typical positive value
    "8192", // zero buffer size
    "0", // negative value – should be forwarded unchanged
    "-1024" })
    void getSendBufferSize_variousReturnValues(int mockedReturn) throws Exception {
        // GIVEN – a mocked DatagramSocket that returns the supplied value
        DatagramSocket mockSocket = mock(DatagramSocket.class);
        when(mockSocket.getSendBufferSize()).thenReturn(mockedReturn);
        injectDatagramSocket(mockSocket);
        // WHEN
        int actual = syslogOutputStream.getSendBufferSize();
        // THEN – the method must forward the exact value from the socket
        assertEquals(mockedReturn, actual, "Expected getSendBufferSize() to return the value provided by the DatagramSocket");
    }

    /* --------------------------------------------------------------
     *  Checked exception propagation (SocketException)
     * -------------------------------------------------------------- */
    @Test
    void getSendBufferSize_propagatesSocketException() throws Exception {
        // GIVEN – a mock that throws SocketException
        DatagramSocket mockSocket = mock(DatagramSocket.class);
        when(mockSocket.getSendBufferSize()).thenThrow(new SocketException("simulated"));
        injectDatagramSocket(mockSocket);
        // WHEN / THEN – the same exception must be thrown to the caller
        SocketException thrown = assertThrows(SocketException.class, () -> syslogOutputStream.getSendBufferSize(), "SocketException should be propagated unchanged");
        assertEquals("simulated", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     *  Unchecked exception propagation (RuntimeException, NPE)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] socket throws {0}")
    @CsvSource({ "java.lang.RuntimeException,boom", "java.lang.NullPointerException,nullptr" })
    void getSendBufferSize_propagatesUncheckedException(String exceptionClass, String message) throws Exception {
        // GIVEN – a mock that throws the specified unchecked exception
        DatagramSocket mockSocket = mock(DatagramSocket.class);
        Class<? extends RuntimeException> exClass = (Class<? extends RuntimeException>) Class.forName(exceptionClass);
        RuntimeException toThrow = exClass.getConstructor(String.class).newInstance(message);
        when(mockSocket.getSendBufferSize()).thenThrow(toThrow);
        injectDatagramSocket(mockSocket);
        // WHEN / THEN – the same exception instance type and message must be observed
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> syslogOutputStream.getSendBufferSize(), "Unchecked exception should be propagated unchanged");
        assertEquals(toThrow.getClass(), thrown.getClass());
        assertEquals(message, thrown.getMessage());
    }

    /* --------------------------------------------------------------
     *  Null internal DatagramSocket (e.g., after close)
     * -------------------------------------------------------------- */
    @Test
    void getSendBufferSize_whenDatagramSocketIsNull_throwsNullPointerException() throws Exception {
        // GIVEN – force the private ds field to null (simulating a closed or broken state)
        injectDatagramSocket(null);
        // WHEN / THEN – a NullPointerException is expected
        assertThrows(NullPointerException.class, () -> syslogOutputStream.getSendBufferSize(), "Calling getSendBufferSize() with a null DatagramSocket should throw NPE");
    }
}