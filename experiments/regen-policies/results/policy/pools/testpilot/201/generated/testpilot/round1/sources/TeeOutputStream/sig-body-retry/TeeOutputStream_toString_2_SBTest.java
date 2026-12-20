package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link TeeOutputStream#toString()} implementation.
 */
public class TeeOutputStream_toString_2_SBTest {

    @Test
    public void testToString() throws IOException {
        // Prepare a real backing stream that we can inspect later
        ByteArrayOutputStream backing = new ByteArrayOutputStream();

        // Wrap the backing stream in a PrintStream because the current
        // TeeOutputStream constructor expects a PrintStream.
        PrintStream printStream = new PrintStream(backing, true, StandardCharsets.UTF_8.name());

        // Create the TeeOutputStream that writes to the PrintStream.
        // (The implementation internally duplicates the output to a secondary
        //  sink – for this test we are only interested in the primary stream.)
        TeeOutputStream tee = new TeeOutputStream(printStream);

        // Write a known string
        String expected = "Hello TeeOutputStream!";
        byte[] bytes = expected.getBytes(StandardCharsets.UTF_8);
        tee.write(bytes);
        tee.flush();

        // Verify that toString() returns the data written to the internal ByteArrayOutputStream
        assertEquals("TeeOutputStream#toString() should reflect the data written",
                expected, tee.toString());

        // Also verify that the backing ByteArrayOutputStream contains the same data
        assertEquals("Backing ByteArrayOutputStream should contain the same data",
                expected, backing.toString(StandardCharsets.UTF_8.name()));
    }
}
