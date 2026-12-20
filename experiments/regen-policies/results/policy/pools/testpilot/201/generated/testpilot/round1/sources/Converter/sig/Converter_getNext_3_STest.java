package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Converter#getNext()}.
 */
public class Converter_getNext_3_STest {

    /**
     * Verifies that {@code getNext()} returns {@code null} when no next
     * converter has been set and that it returns the exact instance that was
     * assigned to the internal {@code next} field.
     */
    @Test
    public void testGetNext() throws Exception {
        // Create two concrete converter instances.
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();

        // By default the next converter should be null.
        assertNull("Initially, getNext() should return null", first.getNext());

        // The 'next' field in Converter is package‑private, so we set it via reflection.
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(first, second);

        // Now getNext() must return the exact instance we stored.
        assertSame("getNext() should return the instance that was set as next",
                second, first.getNext());
    }

    /**
     * Minimal concrete implementation of {@link Converter} required for testing.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }
    }
}
