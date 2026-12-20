package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_setNext_2_STest {

    // Simple concrete implementation of the abstract Converter class
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    @Test
    public void testSetNext() {
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();

        // initially there is no next converter
        assertNull("Next should be null before setNext is called", first.getNext());

        // set the next converter and verify
        first.setNext(second);
        assertSame("Next should be the converter that was set", second, first.getNext());

        // ensure that the second converter's next is still null (no side‑effects)
        assertNull("Second converter's next should still be null", second.getNext());

        // trying to set the next converter again (even to null) must fail
        try {
            first.setNext(null);
            fail("Expected IllegalStateException when setting next a second time");
        } catch (IllegalStateException e) {
            // expected exception – test passes
        }
    }
}
