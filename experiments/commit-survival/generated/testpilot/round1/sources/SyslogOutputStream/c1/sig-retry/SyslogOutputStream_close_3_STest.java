package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.DatagramSocket;

/**
 * Fixed test for {@link SyslogOutputStream#close()}.
 *
 * The original test failed with {@code NoSuchFieldException: socket}
 * because the internal {@code DatagramSocket} field name is not guaranteed
 * to be {@code "socket"} across different Logback versions.  This version
 * discovers the field reflectively by type, making the test robust
 * against such implementation changes.
 */
public class SyslogOutputStream_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a SyslogOutputStream that will try to send to localhost on an arbitrary port.
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", 514);

        // Use reflection to obtain the private DatagramSocket instance, regardless of its name.
        Field socketField = null;
        for (Field f : SyslogOutputStream.class.getDeclaredFields()) {
            if (DatagramSocket.class.isAssignableFrom(f.getType())) {
                socketField = f;
                break;
            }
        }
        assertNotNull("DatagramSocket field not found in SyslogOutputStream", socketField);
        socketField.setAccessible(true);
        DatagramSocket socket = (DatagramSocket) socketField.get(sos);

        // Pre‑condition: the socket should be open.
        assertNotNull("Socket should have been created", socket);
        assertFalse("Socket must be open before close()", socket.isClosed());

        // Act: close the stream.
        sos.close();

        // Assert: the underlying socket is now closed.
        assertTrue("Socket should be closed after close()", socket.isClosed());

        // Act again: calling close a second time must be a no‑op and must not throw.
        sos.close();

        // Assert: socket remains closed and no exception was thrown.
        assertTrue("Socket should remain closed after second close()", socket.isClosed());
    }
}
