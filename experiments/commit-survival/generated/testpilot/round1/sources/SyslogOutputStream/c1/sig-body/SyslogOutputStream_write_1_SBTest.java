package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code write(byte[], int, int)} method of {@link SyslogOutputStream}.
 * The test verifies that the method correctly forwards the specified slice of the
 * input byte array to the underlying {@link ByteArrayOutputStream}.
 */
public class SyslogOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException {
        // Prepare source data
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Use a ByteArrayOutputStream as the underlying sink so we can inspect the result
        ByteArrayOutputStream underlying = new ByteArrayOutputStream();

        // SyslogOutputStream has a constructor that accepts an OutputStream (used for testing)
        SyslogOutputStream syslogOut = new SyslogOutputStream(underlying);

        // Write the first part ("Hello")
        syslogOut.write(source, 0, 5);
        // Write the second part ("World") using an offset
        syslogOut.write(source, 5, 5);

        // Verify that the underlying stream received exactly the concatenated bytes
        byte[] expected = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("The bytes written to the underlying stream should match the expected sequence",
                expected, underlying.toByteArray());
    }
}
