package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_STest {

    @Test
    public void testToByteArray() throws Exception {
        // Arrange: a real delegate PrintStream backed by a ByteArrayOutputStream
        ByteArrayOutputStream delegateBuffer = new ByteArrayOutputStream();
        PrintStream delegate = new PrintStream(delegateBuffer, true, StandardCharsets.UTF_8.name());
        TeeOutputStream tee = new TeeOutputStream(delegate);

        // Act: write a known byte sequence and flush
        byte[] expected = "Logback TeeOutputStream test".getBytes(StandardCharsets.UTF_8);
        tee.write(expected);
        tee.flush();

        // Assert: the internal buffer of TeeOutputStream returns exactly what was written
        byte[] actual = tee.toByteArray();
        assertArrayEquals(
                "The byte array returned by toByteArray() must match the data written",
                expected, actual);

        // Also verify that the delegate PrintStream received the same data
        assertArrayEquals(
                "The delegate PrintStream must contain the same data that was written",
                expected, delegateBuffer.toByteArray());
    }
}
