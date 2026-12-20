package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link Converter#setNext(Converter)}.
 *
 * The original test failed because {@link Converter} is abstract and requires an
 * implementation of the {@code convert(Object)} method.  The anonymous subclasses
 * now provide a minimal implementation that simply returns {@code null}.
 */
public class Converter_setNext_2_SBTest {

    @Test
    public void testSetNext() throws Exception {
        // Create two simple Converter instances (anonymous subclasses) with a dummy convert implementation
        Converter<Object> first = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                // No real conversion needed for this test
                return null;
            }
        };
        Converter<Object> second = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };

        // First call should succeed
        first.setNext(second);

        // Verify that the internal 'next' field now points to 'second'
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actualNext = nextField.get(first);
        assertSame("The next converter should be set to the provided instance", second, actualNext);

        // Second call should throw IllegalStateException
        try {
            first.setNext(new Converter<Object>() {
                @Override
                public String convert(Object event) {
                    return null;
                }
            });
            fail("Expected IllegalStateException when setting next converter a second time");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
            assertEquals("Next converter has been already set", e.getMessage());
        }
    }
}
