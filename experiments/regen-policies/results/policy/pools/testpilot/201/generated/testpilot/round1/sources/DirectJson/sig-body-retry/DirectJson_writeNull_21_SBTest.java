package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#writeNull()}.
 *
 * The implementation of {@code writeNull()} appends the JSON literal {@code null}
 * followed by the key/value separator (a colon) to the internal buffer.
 * This test verifies that the expected characters are written.
 */
public class DirectJson_writeNull_21_SBTest {

    @Test
    public void testWriteNull() {
        // Arrange: create a fresh DirectJson instance.
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test.
        directJson.writeNull();

        // Assert: the output should be the literal "null" followed by the key/value separator ':'.
        assertEquals("null:", directJson.toString());
    }
}
