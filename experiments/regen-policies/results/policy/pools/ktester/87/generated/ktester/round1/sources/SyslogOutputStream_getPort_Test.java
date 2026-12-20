package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.DatagramSocket;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_getPort_Test {

    private static final String HOST = "localhost";

    // typical syslog port, any int works
    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a fresh instance for each test to avoid state leakage.
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the stream to release the underlying DatagramSocket.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Helper that forces the private final {@code port} field to a given value.
     */
    private void setPortViaReflection(SyslogOutputStream instance, int newPort) throws Exception {
        Field portField = SyslogOutputStream.class.getDeclaredField("port");
        portField.setAccessible(true);
        portField.setInt(instance, newPort);
    }

    @Test
    void getPort_returnsPortProvidedInConstructor() {
        // given – the instance is created in @BeforeEach with PORT
        // when
        int actualPort = syslogOutputStream.getPort();
        // then
        assertEquals(PORT, actualPort, "SyslogOutputStream#getPort() should return the port passed to the constructor");
    }

    @Test
    void getPort_returnsZeroWhenConstructedWithZero() throws Exception {
        SyslogOutputStream zeroPortStream = new SyslogOutputStream(HOST, 0);
        assertEquals(0, zeroPortStream.getPort(), "Port 0 must be returned unchanged");
        zeroPortStream.close();
    }

    @Test
    void getPort_returnsMaximumValidPort() throws Exception {
        SyslogOutputStream maxPortStream = new SyslogOutputStream(HOST, 65535);
        assertEquals(65535, maxPortStream.getPort(), "Maximum valid port (65535) must be returned unchanged");
        maxPortStream.close();
    }

    @Test
    void getPort_reflectionSetsNegativeMinusOne() throws Exception {
        // start with a normal instance, then force the field to -1
        setPortViaReflection(syslogOutputStream, -1);
        assertEquals(-1, syslogOutputStream.getPort(), "Reflection‑forced value -1 must be returned unchanged");
    }

    @Test
    void getPort_reflectionSetsNegativeMinusHundred() throws Exception {
        setPortViaReflection(syslogOutputStream, -100);
        assertEquals(-100, syslogOutputStream.getPort(), "Reflection‑forced value -100 must be returned unchanged");
    }

    @Test
    void getPort_unchangedAfterWriteAndFlush() throws IOException {
        // perform a no‑op write and a flush; these must not modify the port field
        syslogOutputStream.write(new byte[0], 0, 0);
        syslogOutputStream.flush();
        assertEquals(514, syslogOutputStream.getPort(), "Port must remain unchanged after write/flush operations");
    }

    @Test
    void getPort_afterCloseReturnsOriginalPort() throws Exception {
        syslogOutputStream.close();
        assertEquals(514, syslogOutputStream.getPort(), "Closing the stream must not alter the stored port");
    }

    @Test
    void getPort_afterWriteExceptionReturnsOriginalPort() throws Exception {
        // Closing the underlying socket forces the next write to fail with IOException.
        syslogOutputStream.close();
        try {
            syslogOutputStream.write(new byte[] { 1, 2, 3 }, 0, 3);
            fail("Expected IOException because the socket is closed");
        } catch (IOException expected) {
            // Expected path – ignore.
        }
        // Even after the failure, getPort() must still report the original value.
        assertEquals(514, syslogOutputStream.getPort(), "Port must stay unchanged after a write exception");
    }

    @Test
    void getPort_afterMultipleWritesAndFlushes() throws Exception {
        SyslogOutputStream stream = new SyslogOutputStream(HOST, 1514);
        byte[] payload = "test".getBytes();
        // perform several writes and flushes
        for (int i = 0; i < 5; i++) {
            stream.write(payload, 0, payload.length);
            stream.flush();
        }
        assertEquals(1514, stream.getPort(), "Port must remain unchanged after many writes and flushes");
        stream.close();
    }

    @Test
    void getPort_independentInstancesHoldTheirOwnValues() throws Exception {
        SyslogOutputStream first = new SyslogOutputStream(HOST, 514);
        SyslogOutputStream second = new SyslogOutputStream(HOST, 1514);
        assertAll("different instances", () -> assertEquals(514, first.getPort(), "First instance should return 514"), () -> assertEquals(1514, second.getPort(), "Second instance should return 1514"));
        first.close();
        second.close();
    }

    @Test
    void getPort_zeroPortAfterZeroLengthWrite() throws Exception {
        SyslogOutputStream zeroPortStream = new SyslogOutputStream(HOST, 0);
        // zero‑length write
        zeroPortStream.write(new byte[0], 0, 0);
        assertEquals(0, zeroPortStream.getPort(), "Port 0 must stay unchanged after a zero‑length write");
        zeroPortStream.close();
    }
}
