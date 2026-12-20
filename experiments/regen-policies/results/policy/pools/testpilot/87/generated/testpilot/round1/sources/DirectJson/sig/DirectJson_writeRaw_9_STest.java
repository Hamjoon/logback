package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeRaw(byte[])}.
 * The test verifies that raw byte arrays are correctly appended to the internal
 * JSON representation and that successive calls concatenate their contents.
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

        // Assert: the internal representation should be the concatenation of both chunks.
        String expected = " \"name\": \"Logback\", \"level\": \"INFO\"";
        assertEquals("The JSON content written by writeRaw(byte[]) does not match the expected value.",
                     expected, json.toString());
    }
}
