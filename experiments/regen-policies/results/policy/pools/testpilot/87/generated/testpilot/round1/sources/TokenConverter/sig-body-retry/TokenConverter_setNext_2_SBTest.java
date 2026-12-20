package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setNext(TokenConverter)}.
 */
public class TokenConverter_setNext_2_SBTest {

    /**
     * Minimal concrete subclass of {@link TokenConverter} to allow instantiation.
     * The {@code TokenConverter} class requires an {@code int} argument in its
     * constructor, so we simply forward a dummy value (e.g., {@code 0}).
     * No methods need to be overridden because {@code TokenConverter} already
     * provides a concrete implementation of {@code convert(...)}.
     */
    private static class DummyTokenConverter extends TokenConverter {
        DummyTokenConverter() {
            super(0); // the required int argument; the actual value is irrelevant for this test
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // Arrange: two distinct converters
        TokenConverter first = new DummyTokenConverter();
        TokenConverter second = new DummyTokenConverter();

        // Act: set the next converter
        first.setNext(second);

        // Assert: the private 'next' field now references 'second'
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actualNext = nextField.get(first);
        assertSame("The 'next' field should reference the converter passed to setNext", second, actualNext);

        // Act: set the next converter to null
        first.setNext(null);

        // Assert: the private 'next' field is now null
        Object actualNextAfterNull = nextField.get(first);
        assertNull("The 'next' field should be null after setting null", actualNextAfterNull);
    }
}
