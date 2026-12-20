package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getNext_3_SBTest {

    @Test
    public void testGetNext() {
        // Create two concrete Converter instances using anonymous subclasses
        Converter<String> first = new Converter<String>() {
            @Override
            public String convert(String event) {
                // Simple stub implementation for testing purposes
                return null;
            }
        };
        Converter<String> second = new Converter<String>() {
            @Override
            public String convert(String event) {
                // Simple stub implementation for testing purposes
                return null;
            }
        };

        // By default the next reference should be null
        assertNull("Initially, getNext() should return null", first.getNext());

        // Set the next converter and verify that getNext() returns the same instance
        first.setNext(second);
        assertSame("After setting, getNext() should return the assigned converter", second, first.getNext());
    }
}
