package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConverterUtil#startConverters(Converter)}.
 */
public class ConverterUtil_startConverters_1_SBDTest {

    /**
     * A minimal {@link DynamicConverter} that records whether {@code start()} was invoked.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void setContext(Context context) {
            // no‑op for the test
        }

        @Override
        public void setContextAware(ContextAware ca) {
            // no‑op for the test
        }

        @Override
        public String convert(String event) {
            return null;
        }
    }

    /**
     * A minimal {@link CompositeConverter} that records whether {@code start()} was invoked
     * and allows a child converter to be attached.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        boolean started = false;

        @Override
        public void start() {
            super.start();          // keep the normal start behaviour
            started = true;         // record that start() was called
        }

        @Override
        public void setContext(Context context) {
            // no‑op for the test
        }

        @Override
        public void setContextAware(ContextAware ca) {
            // no‑op for the test
        }

        @Override
        public String convert(String event) {
            return null;
        }

        @Override
        protected String transform(String event, String in) {
            // not used in this test
            return in;
        }

        /**
         * Helper to attach a child converter so that {@link ConverterUtil#startConverters}
         * can discover it.
         */
        public void addChild(Converter<String> child) {
            this.childConverters.add(child);
        }
    }

    @Test
    public void testStartConverters() {
        // Build a chain:
        // head (Composite) -> next (Dynamic)
        // head has a child (Dynamic) that should be started recursively.
        TestCompositeConverter head = new TestCompositeConverter();
        TestDynamicConverter child = new TestDynamicConverter();
        TestDynamicConverter next = new TestDynamicConverter();

        // Wire the composite's child and the next link.
        head.addChild(child);
        head.setNext(next);

        // Invoke the method under test.
        ConverterUtil.startConverters(head);

        // Verify that start() was called on every converter in the structure.
        assertTrue("Composite converter should have been started", head.started);
        assertTrue("Child dynamic converter should have been started", child.started);
        assertTrue("Next dynamic converter should have been started", next.started);
    }
}
