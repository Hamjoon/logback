package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_getSendBufferSize_Test {

    private SyslogOutputStream syslogOutputStream;

    // underlying socket obtained via reflection
    private DatagramSocket datagramSocket;

    /**
     * Real socket obtained from the instance (used for the normal‑behaviour tests).
     */
    private DatagramSocket realDatagramSocket;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException, NoSuchFieldException, IllegalAccessException {
        // Create the instance under test. The constructor creates a new DatagramSocket.
        syslogOutputStream = new SyslogOutputStream("localhost", 514);
        // Obtain the private 'ds' field so we can manipulate / inspect the real socket.
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        datagramSocket = (DatagramSocket) dsField.get(syslogOutputStream);
        // same underlying socket
        realDatagramSocket = datagramSocket;
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the stream (and thus the socket) is closed after each test.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /* --------------------------------------------------------------
     *  Helper – inject a mock DatagramSocket into the private field.
     * -------------------------------------------------------------- */
    private void injectMockSocket(DatagramSocket mockSocket) throws Exception {
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, mockSocket);
    }

    @Test
    void getSendBufferSize_returnsSameValueAsSocket() throws SocketException {
        // GIVEN – the underlying socket's current send buffer size
        int expected = datagramSocket.getSendBufferSize();
        // WHEN – we call the method under test
        int actual = syslogOutputStream.getSendBufferSize();
        // THEN – the values must be identical
        assertEquals(expected, actual, "SyslogOutputStream#getSendBufferSize should delegate to the DatagramSocket");
    }

    @Test
    void getSendBufferSize_reflectsChangesMadeToSocket() throws SocketException {
        // GIVEN – we change the socket's send buffer size
        int newSize = 65535;
        datagramSocket.setSendBufferSize(newSize);
        // WHEN – we query the method under test
        int actual = syslogOutputStream.getSendBufferSize();
        // THEN – it should report the updated size
        assertEquals(newSize, actual, "SyslogOutputStream#getSendBufferSize should reflect modifications to the underlying socket");
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – parameterised test
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ expected={0}")
    @CsvSource({ "8192", "0", "65535" })
    void getSendBufferSize_returnsExactSocketValue(int expectedSize) throws Exception {
        // GIVEN – force the underlying socket to have the expected size.
        realDatagramSocket.setSendBufferSize(expectedSize);
        // WHEN
        int actual = syslogOutputStream.getSendBufferSize();
        // THEN
        assertEquals(expectedSize, actual, "The returned size must match the DatagramSocket's send buffer size");
    }

    /* --------------------------------------------------------------
     *  Exception handling – checked SocketException
     * -------------------------------------------------------------- */
//     @Test
//     void getSendBufferSize_propagatesSocketException() throws Exception {
//         // GIVEN – replace the real socket with a mock that throws SocketException.
//         DatagramSocket mockSocket = mock(DatagramSocket.class);
//         when(mockSocket.getSendBufferSize()).thenThrow(new SocketException("mocked"));
//         injectMockSocket(mockSocket);
//         // WHEN / THEN – the exception should propagate unchanged.
//         SocketException thrown = assertThrows(SocketException.class, () -> syslogOutputStream.getSendBufferSize(), "SocketException must be propagated");
//         assertEquals("mocked", thrown.getMessage());
//     }

    /* --------------------------------------------------------------
     *  Exception handling – unchecked RuntimeException (e.g., SecurityException)
     * -------------------------------------------------------------- */
//     @Test
//     void getSendBufferSize_propagatesRuntimeException() throws Exception {
//         // GIVEN – mock that throws a SecurityException.
//         DatagramSocket mockSocket = mock(DatagramSocket.class);
//         when(mockSocket.getSendBufferSize()).thenThrow(new SecurityException("security"));
//         injectMockSocket(mockSocket);
//         // WHEN / THEN – unchecked exception must bubble up.
//         SecurityException thrown = assertThrows(SecurityException.class, () -> syslogOutputStream.getSendBufferSize(), "RuntimeException must be propagated");
//         assertEquals("security", thrown.getMessage());
//     }

    /* --------------------------------------------------------------
     *  Edge case – internal socket is null
     * -------------------------------------------------------------- */
    @Test
    void getSendBufferSize_whenSocketIsNull_throwsNullPointerException() throws Exception {
        // GIVEN – set the private field to null via reflection.
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, null);
        // WHEN / THEN – NPE is expected.
        assertThrows(NullPointerException.class, () -> syslogOutputStream.getSendBufferSize(), "Calling getSendBufferSize with a null DatagramSocket should throw NPE");
    }
}