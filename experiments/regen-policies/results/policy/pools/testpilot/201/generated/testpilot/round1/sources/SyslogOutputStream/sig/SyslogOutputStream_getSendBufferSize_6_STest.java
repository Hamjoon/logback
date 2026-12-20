package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;
import java.net.SocketException;

/**
 * Tests for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_STest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Create a SyslogOutputStream with dummy parameters.
        SyslogOutputStream sos = new SyslogOutputStream(
                "localhost",   // remote host
                514,           // port
                0,             // facility (ignored for this test)
                null,          // suffix pattern
                0,             // max message size
                false          // useTcp = false (UDP) – socket will be created internally
        );

        // Mock a Socket and program its getSendBufferSize() to return a known value.
        Socket mockSocket = Mockito.mock(Socket.class);
        final int expectedSize = 4096;
        Mockito.when(mockSocket.getSendBufferSize()).thenReturn(expectedSize);

        // Inject the mock socket into the SyslogOutputStream instance via reflection.
        Field socketField = SyslogOutputStream.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(sos, mockSocket);

        // Invoke the method under test.
        int actualSize = sos.getSendBufferSize();

        // Verify the result matches the mocked value.
        assertEquals("The send buffer size should be the value returned by the underlying socket.",
                expectedSize, actualSize);

        // Ensure the socket's getSendBufferSize() was indeed called.
        Mockito.verify(mockSocket).getSendBufferSize();
    }
}
