package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link SyslogOutputStream#write(byte[], int, int)}.
 */
public class SyslogOutputStream_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Sample data to write
        byte[] data = "HelloWorld".getBytes(StandardCharsets.UTF_8); // length = 10

        // Mock the underlying OutputStream that the SyslogOutputStream should delegate to
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // Mock a Socket and make it return the mocked OutputStream
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // Create the SyslogOutputStream that will use the mocked Socket
        SyslogOutputStream syslog = new SyslogOutputStream(mockSocket);

        // ----- act -----------------------------------------------------------
        // Write a slice of the array: offset = 2, length = 5  -> "lloWo"
        syslog.write(data, 2, 5);

        // ----- assert --------------------------------------------------------
        // Verify that the underlying OutputStream received the exact same slice
        Mockito.verify(mockOut, Mockito.times(1)).write(data, 2, 5);
        // Verify that the stream was flushed (the implementation flushes after a TCP write)
        Mockito.verify(mockOut, Mockito.times(1)).flush();
    }
}
