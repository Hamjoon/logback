package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#startConverters(Converter)}.
 */
public class ConverterUtil_startConverters_1_SBTest {

    /**
     * Verifies that {@code startConverters} invokes {@code start()} on every
     * converter in the chain, including child converters of {@link CompositeConverter}
     * instances, and that each converter is started exactly once.
     */
    @Test
    public void testStartConverters() {
        // ----- build a small converter graph -----
        // leaf dynamic converter (will be the child of the composite)
        TestDynamicConverter child = Mockito.spy(new TestDynamicConverter());

        // another leaf dynamic converter (will be the next element after the composite)
        TestDynamicConverter next = Mockito.spy(new TestDynamicConverter());

        // composite converter that holds the child converter
        TestCompositeConverter composite = Mockito.spy(new TestCompositeConverter(child));
        // link the composite to the next converter
        composite.setNext(next);

        // ----- invoke the method under test -----
        ConverterUtil.startConverters(composite);

        // ----- verify that start() was called on each converter exactly once -----
        Mockito.verify(composite, Mockito.times(1)).start();
        Mockito.verify(child, Mockito.times(1)).start();
        Mockito.verify(next, Mockito.times(1)).start();
    }

    // -------------------------------------------------------------------------
    // Minimal concrete implementations of the abstract Logback converter classes
    // -------------------------------------------------------------------------

    /** Simple {@link DynamicConverter} that does nothing in {@code start()}. */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }
    }

    /**
     * Simple {@link CompositeConverter} that simply stores the supplied child
     * converter. The {@code start()} implementation is inherited from
     * {@link DynamicConverter}, which ultimately delegates to {@link
     * ch.qos.logback.core.spi.ContextAwareBase#start()}.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        TestCompositeConverter(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }

        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for the test – simply return the input.
            return in;
        }
    }
}
