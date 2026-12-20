package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests the {@link SyslogOutputStream#close()} method.
 * <p>
 * The test injects a Mockito mock {@link Socket} into a {@code SyslogOutputStream}
 * instance (using reflection) and verifies that {@code close()} delegates to the
 * underlying socket's {@code close()} method and clears the reference.
 * </p>
 */
public class SyslogOutputStream_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // SyslogOutputStream only provides a (host, port) constructor in the current version.
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Prepare a mock Socket and inject it into the private 'socket' field.
        Socket mockSocket = Mockito.mock(Socket.class);
        Field socketField = SyslogOutputStream.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(sos, mockSocket);

        // Ensure the DatagramSocket field is null so that only the TCP path is exercised.
        Field dgramField = SyslogOutputStream.class.getDeclaredField("datagramSocket");
        dgramField.setAccessible(true);
        dgramField.set(sos, null);

        // Invoke close() – it should close the injected mock socket.
        sos.close();

        // Verify that the mock socket's close() method was called exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // After closing, the internal socket reference should be cleared (set to null).
        assertNull("Socket reference should be cleared after close()", socketField.get(sos));
    }
}
