package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterUtil_startConverters_1_STest {

    /**
     * Simple concrete implementation of the abstract {@link Converter} class.
     * It provides a no‑op {@code convert} implementation and inherits the
     * {@code start()} and {@code isStarted()} behavior from
     * {@link ch.qos.logback.core.spi.ContextAwareBase}.
     */
    private static class TestConverter extends Converter<Object> {
        @Override
        protected String convert(Object event) {
            // No conversion needed for the test – just return null.
            return null;
        }
    }

    @Test
    public void testStartConverters() {
        // Build a chain of three converters.
        TestConverter c1 = new TestConverter();
        TestConverter c2 = new TestConverter();
        TestConverter c3 = new TestConverter();

        c1.setNext(c2);
        c2.setNext(c3);
        // c3.next is null by default.

        // Verify that none of the converters are started before the call.
        assertFalse(c1.isStarted());
        assertFalse(c2.isStarted());
        assertFalse(c3.isStarted());

        // Invoke the method under test.
        ConverterUtil.startConverters(c1);

        // All converters in the chain should now be started.
        assertTrue(c1.isStarted());
        assertTrue(c2.isStarted());
        assertTrue(c3.isStarted());
    }
}
