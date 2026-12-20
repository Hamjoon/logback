package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@code write(int)} method of {@link SyslogOutputStream}.
 * The method should delegate the supplied byte to the internal {@code ByteArrayOutputStream}
 * (named {@code baos}) that buffers data before it is sent to the remote syslog server.
 */
public class SyslogOutputStream_write_5_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Create an instance.  The default constructor (or any constructor) will
        // initialise the private ByteArrayOutputStream field named "baos".
        SyslogOutputStream sos = new SyslogOutputStream();

        // Write two distinct byte values, one in the ASCII range and one with the
        // high‑order bit set to verify that the sign‑extension handling is correct.
        sos.write('A');          // 0x41
        sos.write(0xFF);        // -1 when interpreted as signed int, should become (byte)0xFF

        // Use reflection to obtain the private baos field.
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(sos);

        // Verify that exactly two bytes have been buffered and that they match the
        // values written above.
        byte[] captured = baos.toByteArray();
        assertEquals("Two bytes should have been written", 2, captured.length);
        assertEquals("First byte should be 'A' (0x41)", (byte) 'A', captured[0]);
        assertEquals("Second byte should be 0xFF", (byte) 0xFF, captured[1]);
    }
}
