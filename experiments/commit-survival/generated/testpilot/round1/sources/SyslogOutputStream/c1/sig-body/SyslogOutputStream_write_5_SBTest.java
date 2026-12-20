package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link SyslogOutputStream#write(int)} implementation.
 */
public class SyslogOutputStream_write_5_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Create a SyslogOutputStream that points to localhost (no actual network traffic is performed
        // because we will inspect the internal ByteArrayOutputStream directly).
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Access the private ByteArrayOutputStream field named "baos".
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(sos);

        // Verify the stream starts empty.
        assertEquals("Baos should be empty before any write", 0, baos.size());

        // Write two distinct bytes.
        sos.write('A');          // 0x41
        sos.write(0xFF);         // 0xFF (255) – only the low‑order 8 bits are kept.

        // Retrieve the underlying byte array.
        byte[] written = baos.toByteArray();

        // Validate that exactly two bytes were written and they match the expected values.
        assertEquals("Two bytes should have been written", 2, written.length);
        assertEquals("First byte should be 'A'", (byte) 'A', written[0]);
        assertEquals("Second byte should be 0xFF", (byte) 0xFF, written[1]);
    }
}
