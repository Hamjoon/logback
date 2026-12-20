package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link SyslogOutputStream#write(int)}.
 *
 * The original test failed because {@code SyslogOutputStream} does not have a
 * no‑arg constructor – it requires a host name and a port.  The test now
 * supplies a dummy host ("localhost") and the standard syslog port (514).  The
 * rest of the test remains unchanged: it writes three bytes, accesses the
 * private {@code baos} field via reflection and verifies that the internal
 * buffer contains exactly the bytes that were written.
 */
public class SyslogOutputStream_write_5_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create the SyslogOutputStream instance with a dummy host/port
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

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
