package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toString()}.
 */
public class TeeOutputStream_toString_2_STest {

    @Test
    public void testToString() throws IOException {
        // A real buffer that will capture what is written.
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        // Wrap the buffer in a PrintStream because TeeOutputStream expects a PrintStream as its first argument.
        PrintStream primary = new PrintStream(buffer, true, StandardCharsets.UTF_8.name());

        // A dummy output stream that discards everything (simulating the second tee target).
        OutputStream dummy = new OutputStream() {
            @Override
            public void write(int b) {
                // discard
            }
        };

        // Create the TeeOutputStream that writes to both the primary PrintStream and the dummy stream.
        TeeOutputStream tee = new TeeOutputStream(primary, dummy);

        // Write a first chunk.
        String first = "Hello, ";
        tee.write(first.getBytes(StandardCharsets.UTF_8));

        // Write a second chunk.
        String second = "world!";
        tee.write(second.getBytes(StandardCharsets.UTF_8));

        // Flush to ensure all data is pushed to the underlying streams.
        tee.flush();

        // The toString() implementation should return the concatenated content of the buffer.
        String expected = first + second;
        assertEquals("TeeOutputStream#toString() should return the accumulated output",
                expected, tee.toString());
    }
}
