package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.IOException;

public class SyslogOutputStream_write_5_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create the SyslogOutputStream instance
        SyslogOutputStream sos = new SyslogOutputStream();

        // Act: write a sequence of bytes
        sos.write('A');          // 0x41
        sos.write(0x00);         // null byte
        sos.write(255);          // 0xFF (will be truncated to 0xFF & 0xFF)

        // Use reflection to access the private ByteArrayOutputStream field named "baos"
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        java.io.ByteArrayOutputStream baos = (java.io.ByteArrayOutputStream) baosField.get(sos);

        // Assert: the internal buffer contains exactly the three bytes written, in order
        byte[] data = baos.toByteArray();
        assertEquals("Unexpected number of bytes written", 3, data.length);
        assertEquals("First byte mismatch", (byte) 'A', data[0]);
        assertEquals("Second byte mismatch", (byte) 0x00, data[1]);
        assertEquals("Third byte mismatch", (byte) 0xFF, data[2]);
    }
}
