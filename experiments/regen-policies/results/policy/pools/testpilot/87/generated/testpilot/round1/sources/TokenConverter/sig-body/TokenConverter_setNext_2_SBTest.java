package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setNext(TokenConverter)}.
 */
public class TokenConverter_setNext_2_SBTest {

    // Minimal concrete subclass of TokenConverter to allow instantiation.
    private static class DummyTokenConverter extends TokenConverter {
        @Override
        public String convert(Object event) {
            return "";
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
