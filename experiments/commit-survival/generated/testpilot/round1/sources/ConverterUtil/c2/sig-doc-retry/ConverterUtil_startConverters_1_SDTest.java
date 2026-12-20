package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterUtil_startConverters_1_SDTest {

    /**
     * Verifies that {@link ConverterUtil#startConverters(Converter)} traverses the whole
     * converter chain and invokes {@code start()} on each element. The test also checks that
     * passing {@code null} does not throw an exception.
     */
    @Test
    public void testStartConverters() {
        // ----- set up a chain of three converters -----
        TestConverter c1 = new TestConverter();
        TestConverter c2 = new TestConverter();
        TestConverter c3 = new TestConverter();

        // link the converters: c1 -> c2 -> c3
        c1.setNext(c2);
        c2.setNext(c3);
        // c3.next is already null

        // ----- invoke the method under test -----
        ConverterUtil.startConverters(c1);

        // ----- verify that each converter was started -----
        assertTrue("Converter c1 should have been started", c1.started);
        assertTrue("Converter c2 should have been started", c2.started);
        assertTrue("Converter c3 should have been started", c3.started);

        // ----- also verify that a null head is handled gracefully -----
        // No exception should be thrown; nothing to assert.
        ConverterUtil.startConverters(null);
    }

    /**
     * Simple concrete implementation of {@link Converter} that records whether
     * {@code start()} has been called.
     */
    private static class TestConverter extends Converter<Object> {
        boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public String convert(Object event) {
            // No conversion needed for this test; returning null is acceptable.
            return null;
        }
    }
}
