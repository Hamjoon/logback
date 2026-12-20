package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_STest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Create a SyslogOutputStream with the minimal required constructor.
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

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
        assertEquals(
                "The send buffer size should be the value returned by the underlying socket.",
                expectedSize,
                actualSize
        );

        // Ensure the socket's getSendBufferSize() was indeed called.
        Mockito.verify(mockSocket).getSendBufferSize();
    }
}
