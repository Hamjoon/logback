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
 * Tests the {@link TeeOutputStream#toString()} method.
 */
public class TeeOutputStream_toString_2_SBTest {

    @Test
    public void testToString() throws IOException {
        // Prepare a real ByteArrayOutputStream that TeeOutputStream will capture.
        ByteArrayOutputStream captureStream = new ByteArrayOutputStream();

        // Wrap the ByteArrayOutputStream in a PrintStream as required by the constructor.
        PrintStream capturePrintStream = new PrintStream(captureStream, true, StandardCharsets.UTF_8.name());

        // A dummy OutputStream that discards everything – used to simulate the "tee" target.
        OutputStream dummySink = new OutputStream() {
            @Override
            public void write(int b) {
                // discard
            }
        };

        // Create the TeeOutputStream that writes to both streams.
        TeeOutputStream tee = new TeeOutputStream(capturePrintStream, dummySink);

        // Write a known string.
        String expected = "Hello TeeOutputStream!";
        tee.write(expected.getBytes(StandardCharsets.UTF_8));
        tee.flush();

        // Verify that toString() returns exactly what was written.
        assertEquals(expected, tee.toString());

        // Also verify that the underlying captureStream contains the same data.
        assertEquals(expected, captureStream.toString(StandardCharsets.UTF_8.name()));
    }
}
