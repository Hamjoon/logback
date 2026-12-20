package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeRaw(byte[])}.
 * The test verifies that raw byte arrays are correctly appended to the internal
 * JSON representation and that successive calls concatenate their contents.
 *
 * The original test used {@code json.toString()}, which in the current
 * Logback version returns the default {@code Object#toString()} implementation.
 * To obtain the actual JSON content we retrieve the underlying byte buffer
 * via {@link DirectJson#getBytes()} and convert it to a {@code String}.
 */
public class DirectJson_writeRaw_9_STest {

    @Test
    public void testWriteRaw() {
        // Arrange: create a DirectJson instance and two raw byte arrays.
        DirectJson json = new DirectJson();

        byte[] firstChunk = " \"name\": \"Logback\"".getBytes(StandardCharsets.UTF_8);
        byte[] secondChunk = ", \"level\": \"INFO\"".getBytes(StandardCharsets.UTF_8);

        // Act: write the raw chunks.
        json.writeRaw(firstChunk);
        json.writeRaw(secondChunk);

        // Retrieve the JSON content as a String.
        byte[] jsonBytes = json.getBytes();                     // <-- use the proper accessor
        String actual = new String(jsonBytes, StandardCharsets.UTF_8);

        // Assert: the internal representation should be the concatenation of both chunks.
        String expected = " \"name\": \"Logback\", \"level\": \"INFO\"";
        assertEquals(
                "The JSON content written by writeRaw(byte[]) does not match the expected value.",
                expected,
                actual);
    }
}
