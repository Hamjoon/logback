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
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogOutputStream#write(byte[], int, int)}.
 *
 * The original test tried to use a constructor that no longer exists
 * ( {@code SyslogOutputStream(Socket)} ).  The current Logback version only
 * provides {@code SyslogOutputStream(String host, int port)} which creates a
 * real socket.  To keep the test fast, deterministic and free from network
 * side‑effects we construct the object with dummy parameters and then replace
 * the internal {@code OutputStream} (and {@code Socket}) with mocks via
 * reflection.
 */
public class SyslogOutputStream_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Sample data to write
        byte[] data = "HelloWorld".getBytes(StandardCharsets.UTF_8); // length = 10

        // Mock the underlying OutputStream that the SyslogOutputStream should delegate to
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // Mock a Socket – only needed so that close() does not try to close a real socket
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // Create the SyslogOutputStream with dummy host/port (no real connection will be made)
        SyslogOutputStream syslog = new SyslogOutputStream("dummyHost", 12345);

        // Replace the private fields 'socket' and 'outputStream' with our mocks
        setPrivateField(syslog, "socket", mockSocket);
        setPrivateField(syslog, "outputStream", mockOut);

        // ----- act -----------------------------------------------------------
        // Write a slice of the array: offset = 2, length = 5  -> "lloWo"
        syslog.write(data, 2, 5);

        // ----- assert --------------------------------------------------------
        // Verify that the underlying OutputStream received the exact same slice
        Mockito.verify(mockOut, Mockito.times(1)).write(data, 2, 5);
        // Verify that the stream was flushed (the implementation flushes after a TCP write)
        Mockito.verify(mockOut, Mockito.times(1)).flush();
    }

    /**
     * Utility method that uses reflection to set a private field on an object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
