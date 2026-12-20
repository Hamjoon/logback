package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Converter_setNext_2_SBTest {

    @Test
    public void testSetNext() throws Exception {
        // Create two simple concrete Converter instances
        Converter<Object> first = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "first";
            }
        };
        Converter<Object> second = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "second";
            }
        };

        // First call should succeed
        first.setNext(second);

        // Verify that the internal 'next' field was set to 'second'
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object nextValue = nextField.get(first);
        assertSame("The next converter should be the one that was set", second, nextValue);

        // Second call should throw IllegalStateException
        try {
            first.setNext(second);
            fail("Calling setNext a second time should have thrown IllegalStateException");
        } catch (IllegalStateException ise) {
            // expected exception
            assertEquals("Next converter has been already set", ise.getMessage());
        }
    }
}
