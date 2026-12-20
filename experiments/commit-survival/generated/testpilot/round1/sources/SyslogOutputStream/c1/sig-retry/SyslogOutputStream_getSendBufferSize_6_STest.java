package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.Socket;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Test for {@link SyslogOutputStream#getSendBufferSize()}.
 *
 * The original test tried to access a field named {@code socket} via reflection,
 * but in newer versions of Logback the field name has changed (e.g. {@code socket},
 * {@code clientSocket}, etc.).  To make the test robust we locate the first
 * {@link Socket}‑typed field in {@link SyslogOutputStream} and inject a mock
 * instance into it.
 */
public class SyslogOutputStream_getSendBufferSize_6_STest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Create a SyslogOutputStream instance (host/port are irrelevant for this test)
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Mock a Socket and stub getSendBufferSize()
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getSendBufferSize()).thenReturn(12345);

        // Find the Socket field (its name may vary across Logback versions)
        Field socketField = null;
        for (Field f : SyslogOutputStream.class.getDeclaredFields()) {
            if (Socket.class.isAssignableFrom(f.getType())) {
                socketField = f;
                break;
            }
        }
        if (socketField == null) {
            fail("Unable to locate a Socket field inside SyslogOutputStream");
        }

        // Inject the mock socket
        socketField.setAccessible(true);
        socketField.set(sos, mockSocket);

        // Call the method under test and verify the returned value
        int sendBufferSize = sos.getSendBufferSize();
        assertEquals("The send buffer size should match the stubbed value", 12345, sendBufferSize);
    }
}
