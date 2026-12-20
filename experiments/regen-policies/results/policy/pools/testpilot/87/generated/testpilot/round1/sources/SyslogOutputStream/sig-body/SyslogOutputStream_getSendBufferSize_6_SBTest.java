package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.SocketException;

/**
 * Tests for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_SBTest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Create a SyslogOutputStream instance (host/port are irrelevant for this test)
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Mock the internal DatagramSocket to control its behaviour
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        int expectedSize = 12345;
        Mockito.when(mockSocket.getSendBufferSize()).thenReturn(expectedSize);

        // Replace the private 'ds' field with our mock
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(sos, mockSocket);

        // Invoke the method under test
        int actualSize = sos.getSendBufferSize();

        // Verify the result matches the mocked value
        assertEquals("The send buffer size should be the value returned by the mocked DatagramSocket",
                expectedSize, actualSize);

        // Ensure the underlying socket method was indeed called
        Mockito.verify(mockSocket).getSendBufferSize();
    }
}
