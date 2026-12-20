package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Converter_setNext_2_SBTest {

    @Test
    public void testSetNext() throws Exception {
        // Create two simple Converter instances (anonymous subclasses)
        Converter<Object> first = new Converter<Object>() {};
        Converter<Object> second = new Converter<Object>() {};

        // First call should succeed
        first.setNext(second);

        // Verify that the internal 'next' field now points to 'second'
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actualNext = nextField.get(first);
        assertSame("The next converter should be set to the provided instance", second, actualNext);

        // Second call should throw IllegalStateException
        try {
            first.setNext(new Converter<Object>() {});
            fail("Expected IllegalStateException when setting next converter a second time");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
            assertEquals("Next converter has been already set", e.getMessage());
        }
    }
}
