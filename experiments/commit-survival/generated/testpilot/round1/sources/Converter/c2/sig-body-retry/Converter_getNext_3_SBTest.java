package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getNext_3_SBTest {

    @Test
    public void testGetNext() {
        // Create two concrete Converter instances using anonymous subclasses
        Converter<Object> first = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                // Simple stub implementation for testing purposes
                return null;
            }
        };
        Converter<Object> second = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };

        // By default the next reference should be null
        assertNull("Initially, getNext() should return null", first.getNext());

        // Set the next converter and verify that getNext() returns the same instance
        first.setNext(second);
        assertSame("After setNext(), getNext() should return the assigned converter", second, first.getNext());

        // Re‑assign to another converter and verify the change is reflected
        Converter<Object> third = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        first.setNext(third);
        assertSame("After re‑assigning, getNext() should return the new converter", third, first.getNext());

        // Ensure that the second converter's next is still null (independent state)
        assertNull("Unrelated converter should still have null next", second.getNext());
    }
}
