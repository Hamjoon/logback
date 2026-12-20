package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class SyslogOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Create a SyslogOutputStream – the constructor does not perform any network I/O
        SyslogOutputStream syslogOut = new SyslogOutputStream("localhost", 514);

        // Access the private ByteArrayOutputStream that backs the write implementation
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(syslogOut);

        // Verify the internal buffer starts empty
        assertEquals(0, baos.size());

        // Prepare test data
        byte[] data = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Write a slice (offset 5, length 5) → should write "World"
        syslogOut.write(data, 5, 5);
        assertArrayEquals("World".getBytes(StandardCharsets.UTF_8), baos.toByteArray());

        // Write another slice (offset 0, length 5) → should append "Hello"
        syslogOut.write(data, 0, 5);
        assertArrayEquals("WorldHello".getBytes(StandardCharsets.UTF_8), baos.toByteArray());

        // Write with length 0 should leave the buffer unchanged
        syslogOut.write(data, 0, 0);
        assertArrayEquals("WorldHello".getBytes(StandardCharsets.UTF_8), baos.toByteArray());
    }
}
