package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setNext(TokenConverter)}.
 */
public class TokenConverter_setNext_2_SBTest {

    // Minimal concrete implementation of the abstract TokenConverter.
    private static class DummyTokenConverter extends TokenConverter {
        @Override
        public String convert(String token) {
            // Simple pass‑through implementation – the actual conversion logic is irrelevant for this test.
            return token;
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // Arrange: create two distinct TokenConverter instances.
        TokenConverter first = new DummyTokenConverter();
        TokenConverter second = new DummyTokenConverter();

        // Act: set the next converter.
        first.setNext(second);

        // Assert: the private field 'next' of the first instance now references the second instance.
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object fieldValue = nextField.get(first);
        assertSame("The 'next' field should reference the converter passed to setNext()", second, fieldValue);

        // Also verify that setting a null reference clears the link.
        first.setNext(null);
        Object clearedValue = nextField.get(first);
        assertNull("The 'next' field should be null after setting null", clearedValue);
    }
}
