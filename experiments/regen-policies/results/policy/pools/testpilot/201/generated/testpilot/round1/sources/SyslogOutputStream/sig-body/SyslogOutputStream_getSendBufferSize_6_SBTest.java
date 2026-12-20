package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.DatagramSocket;

/**
 * Tests for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_SBTest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Create a SyslogOutputStream instance (host/port are irrelevant for this test)
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Mock the underlying DatagramSocket
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        Mockito.when(mockSocket.getSendBufferSize()).thenReturn(12345);

        // Inject the mock into the SyslogOutputStream via reflection
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(sos, mockSocket);

        // Invoke the method under test
        int sendBufferSize = sos.getSendBufferSize();

        // Verify the result matches the stubbed value
        assertEquals("The send buffer size should be delegated to the DatagramSocket", 12345, sendBufferSize);

        // Ensure the delegation actually happened
        Mockito.verify(mockSocket, Mockito.times(1)).getSendBufferSize();
    }
}
