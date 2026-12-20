package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#setNext(Converter)}.
 */
public class Converter_setNext_2_SBTest {

    // Simple concrete implementation of the abstract Converter class.
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // First call to setNext should succeed.
        Converter<Object> first = new DummyConverter();
        Converter<Object> second = new DummyConverter();
        first.setNext(second);

        // Verify that the internal 'next' field now points to 'second'.
        java.lang.reflect.Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actualNext = nextField.get(first);
        assertSame("The next converter should be the one that was set", second, actualNext);

        // A second call to setNext must fail with IllegalStateException.
        Converter<Object> third = new DummyConverter();
        try {
            first.setNext(third);
            fail("Expected IllegalStateException when setting next converter a second time");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Next converter has been already set"));
        }
    }
}
