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

    // Simple concrete implementation of the abstract Converter class for testing.
    private static class TestConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // No conversion needed for this test.
            return null;
        }
    }

    @Test
    public void testSetNext() {
        // Create two converter instances.
        Converter<String> first = new TestConverter();
        Converter<String> second = new TestConverter();

        // Initially, next should be null.
        assertNull("Initial next should be null", first.getNext());

        // Set the next converter and verify the link.
        first.setNext(second);
        assertSame("setNext should link the provided converter", second, first.getNext());

        // Overwrite the next reference with another instance.
        Converter<String> third = new TestConverter();
        first.setNext(third);
        assertSame("setNext should replace the previous next reference", third, first.getNext());

        // Setting next to null should clear the link.
        first.setNext(null);
        assertNull("setNext(null) should clear the next reference", first.getNext());
    }
}
