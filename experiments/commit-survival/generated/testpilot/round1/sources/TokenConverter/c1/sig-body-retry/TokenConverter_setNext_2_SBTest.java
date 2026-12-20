package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setNext(TokenConverter)}.
 */
public class TokenConverter_setNext_2_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link TokenConverter}.
     * <p>
     * The real {@code TokenConverter} class has a constructor that requires an
     * {@code int} argument (the token type).  For the purpose of this test the
     * actual value is irrelevant, so we simply pass {@code 0}.  The only abstract
     * method that must be implemented is {@code convert(String)}; a simple
     * pass‑through implementation is sufficient because the test exercises only
     * the {@code setNext} behaviour.
     * </p>
     */
    private static class DummyTokenConverter extends TokenConverter {
        DummyTokenConverter() {
            super(0); // the required int argument – the concrete value does not matter here
        }

        @Override
        public String convert(String token) {
            // No real conversion needed for this test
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
