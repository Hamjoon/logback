package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeRaw_8_STest {

    @Test
    public void testWriteRaw() {
        // Arrange: create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: write a sequence of raw characters, including a normal letter,
        // a double‑quote and a newline character.
        directJson.writeRaw('a');
        directJson.writeRaw('"');
        directJson.writeRaw('\n');

        // Assert: the internal buffer should contain exactly the characters
        // written, with no escaping or additional formatting.
        String actual = directJson.getBuffer().toString();   // use the internal buffer
        String expected = "a\"\n";
        assertEquals("DirectJson.writeRaw(char) should write characters verbatim",
                     expected, actual);
    }
}
