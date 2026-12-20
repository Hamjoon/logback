package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link TeeOutputStream}.
 *
 * <p>The original test tried to use a constructor that does not exist in the current
 * Logback version (a two‑argument {@code OutputStream} constructor).  The actual
 * {@code TeeOutputStream} only provides a constructor that accepts a single
 * {@code PrintStream} and tees the output to {@code System.out} and the supplied
 * {@code PrintStream}.  This test therefore creates a {@code PrintStream} that wraps
 * a {@code ByteArrayOutputStream} and verifies that the data written through the
 * {@code TeeOutputStream} can be retrieved via {@code toByteArray()}.</p>
 */
public class TeeOutputStream_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a real ByteArrayOutputStream wrapped in a PrintStream.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());

        // TeeOutputStream writes to both System.out and the supplied PrintStream.
        TeeOutputStream tee = new TeeOutputStream(printStream);

        // Act: write a known byte sequence.
        byte[] expected = "Hello TeeOutputStream".getBytes(StandardCharsets.UTF_8);
        tee.write(expected);
        tee.flush();

        // Assert: the internal byte array matches what was written.
        byte[] actual = tee.toByteArray();
        assertArrayEquals("Byte array returned by toByteArray() should match written data",
                expected, actual);
    }
}
