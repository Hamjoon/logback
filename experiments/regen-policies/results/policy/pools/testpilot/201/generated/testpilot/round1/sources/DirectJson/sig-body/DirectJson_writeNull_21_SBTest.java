package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeNull()}.
 *
 * The implementation of {@code writeNull()} appends the JSON literal {@code null}
 * followed by the key/value separator (a colon) to the internal buffer.
 * This test verifies that the expected characters are written.
 */
public class DirectJson_writeNull_21_SBTest {

    @Test
    public void testWriteNull() throws Exception {
        // Arrange: create a fresh DirectJson instance.
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test.
        directJson.writeNull();

        // Assert: inspect the internal buffer via reflection.
        // DirectJson stores its output in a private field named "buffer".
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(directJson);

        // The buffer is a StringBuilder in the current Logback implementation.
        // If the implementation changes, the test will still fail, which is desirable.
        assertTrue("Buffer should be a StringBuilder", bufferObj instanceof StringBuilder);
        String result = bufferObj.toString();

        // The expected output is the literal "null" followed by the key/value separator ':'.
        assertEquals("null:", result);
    }
}
