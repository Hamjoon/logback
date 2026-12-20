package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#setNext(Converter)}.
 *
 * The original test tried to call {@code setNext} multiple times on the same
 * instance, which is not allowed by the Logback implementation – it throws an
 * {@link IllegalStateException} after the first successful call.  The fixed test
 * now verifies the correct behaviour:
 * <ul>
 *   <li>the first call succeeds and links the provided converter,</li>
 *   <li>any subsequent call (including with {@code null}) throws
 *       {@code IllegalStateException}.</li>
 * </ul>
 */
public class Converter_setNext_2_STest {

    /** Simple concrete implementation of the abstract {@link Converter} class for testing. */
    private static class TestConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // No conversion needed for this test.
            return null;
        }
    }

    @Test
    public void testSetNextSuccess() {
        Converter<String> first = new TestConverter();
        Converter<String> second = new TestConverter();

        // initially there is no next converter
        assertNull("Initial next should be null", first.getNext());

        // first call to setNext should succeed
        first.setNext(second);
        assertSame("setNext should link the provided converter", second, first.getNext());
    }

    @Test
    public void testSetNextAlreadySetThrows() {
        Converter<String> first = new TestConverter();
        Converter<String> second = new TestConverter();
        Converter<String> third = new TestConverter();

        // first call works
        first.setNext(second);
        assertSame(second, first.getNext());

        // any further call must throw IllegalStateException
        try {
            first.setNext(third);
            fail("Expected IllegalStateException when setting next a second time");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testSetNextNullThrows() {
        Converter<String> first = new TestConverter();
        Converter<String> second = new TestConverter();

        // first call works
        first.setNext(second);
        assertSame(second, first.getNext());

        // trying to clear the link with null is also illegal
        try {
            first.setNext(null);
            fail("Expected IllegalStateException when setting next to null after it has been set");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
