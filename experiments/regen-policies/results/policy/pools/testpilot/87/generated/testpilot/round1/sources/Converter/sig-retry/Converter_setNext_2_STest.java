package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#setNext(Converter)}.
 */
public class Converter_setNext_2_STest {

    /**
     * Simple concrete implementation of {@link Converter} that allows us to
     * instantiate the abstract class and expose the {@code getNext()} method.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @Test
    public void testSetNext() {
        // Create three distinct converters
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();
        DummyConverter third = new DummyConverter();

        // Initially, no next converter should be set
        assertNull("Initially next should be null", first.getNext());

        // Set the next converter and verify the link
        first.setNext(second);
        assertSame("first.next should be second", second, first.getNext());

        // Chain another converter and verify the chain
        second.setNext(third);
        assertSame("second.next should be third", third, second.getNext());

        // Verify that the first converter still points to the second (unchanged)
        assertSame("first.next should still be second", second, first.getNext());

        // NOTE: Converter#setNext does not allow resetting the next reference.
        // Therefore we do not attempt to set it to null here, as it would
        // trigger an IllegalStateException.
    }
}
