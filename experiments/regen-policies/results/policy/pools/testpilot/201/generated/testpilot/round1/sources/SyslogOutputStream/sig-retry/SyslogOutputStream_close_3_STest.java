package ch.qos.logback.core.net;

import org.junit.Test;

import java.lang.reflect.Field;
import java.net.DatagramSocket;

import static org.junit.Assert.*;

public class SyslogOutputStream_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // create a SyslogOutputStream that points to the local host
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", 514);

        // locate the DatagramSocket field (its name may vary between Logback versions)
        Field socketField = null;
        for (Field f : SyslogOutputStream.class.getDeclaredFields()) {
            if (DatagramSocket.class.isAssignableFrom(f.getType())) {
                socketField = f;
                break;
            }
        }
        assertNotNull("SyslogOutputStream should contain a DatagramSocket field", socketField);
        socketField.setAccessible(true);
        DatagramSocket socket = (DatagramSocket) socketField.get(sos);
        assertNotNull("DatagramSocket should have been created", socket);
        assertFalse("Socket must be open before close()", socket.isClosed());

        // invoke close() and verify the socket is closed
        sos.close();
        assertTrue("Socket should be closed after close()", socket.isClosed());

        // calling close() a second time must be safe and leave the socket closed
        sos.close();
        assertTrue("Socket should remain closed after a second close()", socket.isClosed());
    }
}
