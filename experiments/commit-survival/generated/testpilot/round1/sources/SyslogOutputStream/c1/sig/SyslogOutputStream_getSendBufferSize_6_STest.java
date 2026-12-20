package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.Socket;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Test for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_STest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Create a SyslogOutputStream instance (the actual host/port are irrelevant for this test)
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Mock a Socket and stub getSendBufferSize()
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getSendBufferSize()).thenReturn(12345);

        // Inject the mock socket into the SyslogOutputStream via reflection
        Field socketField = SyslogOutputStream.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(sos, mockSocket);

        // Call the method under test and verify the returned value
        int sendBufferSize = sos.getSendBufferSize();
        assertEquals("The send buffer size should match the stubbed value", 12345, sendBufferSize);
    }
}
