package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_STest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a backing ByteArrayOutputStream that TeeOutputStream will duplicate to
        ByteArrayOutputStream backing = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(backing);
        TeeOutputStream tee = new TeeOutputStream(printStream);

        // Act: write a known byte sequence
        String first = "Hello, ";
        String second = "World!";
        tee.write(first.getBytes(StandardCharsets.UTF_8));
        tee.write(second.getBytes(StandardCharsets.UTF_8));
        tee.flush(); // ensure all data is pushed to the backing stream

        // Assert: the byte array returned by toByteArray matches the concatenated input
        byte[] expected = (first + second).getBytes(StandardCharsets.UTF_8);
        byte[] actual = tee.toByteArray();

        assertArrayEquals(
                "The byte array returned by toByteArray() should contain all written data in order",
                expected, actual);

        // Additionally verify that the backing stream received the same data
        assertArrayEquals(
                "Backing stream should contain the same bytes as TeeOutputStream",
                expected, backing.toByteArray());
    }
}
