package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_setNext_2_SBTest {

    @Test
    public void testSetNext() {
        // Create a concrete Converter instance (anonymous subclass)
        Converter<Object> first = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };

        // Create another concrete Converter instance to be set as next
        Converter<Object> second = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };

        // First call to setNext should succeed
        first.setNext(second);

        // Second call to setNext should throw IllegalStateException
        try {
            first.setNext(second);
            fail("Expected IllegalStateException when setting next converter a second time");
        } catch (IllegalStateException e) {
            assertEquals("Next converter has been already set", e.getMessage());
        }
    }
}
