package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getNext_3_STest {

    // Simple concrete subclass of the abstract Converter class
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            // No real conversion needed for this test
            return "";
        }
    }

    @Test
    public void testGetNext() {
        // Verify that a newly created converter has no next element
        DummyConverter first = new DummyConverter();
        assertNull("Initially, getNext() should return null", first.getNext());

        // Chain a second converter and verify that getNext() returns it
        DummyConverter second = new DummyConverter();
        // setNext is package‑private/protected in the original class; being in the same package we can call it directly
        first.setNext(second);
        assertSame("After setting, getNext() should return the exact instance supplied", second, first.getNext());
    }
}
