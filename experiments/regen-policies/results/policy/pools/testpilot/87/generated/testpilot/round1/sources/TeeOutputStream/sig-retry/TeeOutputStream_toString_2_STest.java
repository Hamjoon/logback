package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toString()}.
 */
public class TeeOutputStream_toString_2_STest {

    @Test
    public void testToString() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the data and a dummy sink.
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        // TeeOutputStream expects a PrintStream as the first argument.
        PrintStream capturePrintStream = new PrintStream(capture, true, StandardCharsets.UTF_8.name());

        OutputStream dummySink = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                // discard
            }
        };
        TeeOutputStream tee = new TeeOutputStream(capturePrintStream, dummySink);

        // Act: write a known string.
        String payload = "Hello, TeeOutputStream!";
        tee.write(payload.getBytes(StandardCharsets.UTF_8));
        tee.flush();

        // Assert: toString() should reflect the data written to the capture stream.
        assertEquals(payload, tee.toString());

        // Act: write additional data.
        String more = " More data.";
        tee.write(more.getBytes(StandardCharsets.UTF_8));
        tee.flush();

        // Assert: toString() should now contain the concatenated result.
        assertEquals(payload + more, tee.toString());
    }
}
