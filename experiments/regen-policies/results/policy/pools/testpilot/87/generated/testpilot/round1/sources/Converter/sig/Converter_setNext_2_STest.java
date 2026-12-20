package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // Setting next to null should clear the reference
        first.setNext(null);
        assertNull("first.next should be null after setting to null", first.getNext());
    }
}
