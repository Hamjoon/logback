package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setNext(TokenConverter)}.
 */
public class TokenConverter_setNext_2_SBTest {

    /**
     * A minimal concrete implementation of {@link TokenConverter} so that we can
     * instantiate it. The {@code convert} method is not used in this test.
     */
    private static class DummyTokenConverter extends TokenConverter {
        @Override
        public String convert(String token) {
            return token; // simple pass‑through implementation
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // Arrange: create two distinct TokenConverter instances
        TokenConverter first = new DummyTokenConverter();
        TokenConverter second = new DummyTokenConverter();

        // Act: link the first converter to the second
        first.setNext(second);

        // Assert: the private field "next" of the first instance now references the second instance
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actualNext = nextField.get(first);
        assertSame("The 'next' field should reference the TokenConverter passed to setNext()", second, actualNext);
    }
}
