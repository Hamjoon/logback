package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link SyslogOutputStream#write(byte[], int, int)} method.
 * The test verifies that the method forwards exactly the requested slice
 * of the supplied byte array to the underlying socket output stream.
 */
public class SyslogOutputStream_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: source data and the slice we expect to be written
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        int offset = 2;               // start at 'l' (0‑based)
        int len = 5;                  // "lloWo"
        byte[] expected = new byte[len];
        System.arraycopy(source, offset, expected, 0, len);

        // Mock a Socket whose getOutputStream() returns a controllable ByteArrayOutputStream
        ByteArrayOutputStream underlying = new ByteArrayOutputStream();
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(underlying);

        // Create the SyslogOutputStream under test
        SyslogOutputStream syslogOut = new SyslogOutputStream(mockSocket);

        // Act: write the slice
        syslogOut.write(source, offset, len);
        syslogOut.flush(); // ensure any buffered data is pushed

        // Assert: the underlying stream received exactly the expected bytes
        byte[] actual = underlying.toByteArray();
        assertArrayEquals("The bytes written to the socket do not match the expected slice",
                expected, actual);
    }
}
