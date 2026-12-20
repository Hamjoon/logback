package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConverterUtil#startConverters(Converter)}.
 */
public class ConverterUtil_startConverters_1_SBDTest {

    /**
     * Verifies that {@code startConverters} walks the whole converter chain,
     * starts every {@link DynamicConverter}, recurses into the child converter
     * of a {@link CompositeConverter}, and respects the order (child before
     * its composite parent).
     */
    @Test
    public void testStartConverters() {
        // ----- build a chain -------------------------------------------------
        // leaf – a simple DynamicConverter that will be the child of a composite
        DummyDynamic leaf = new DummyDynamic("leaf");

        // composite – has the leaf as its child
        DummyComposite composite = new DummyComposite("composite", leaf);

        // head – a DynamicConverter that precedes the composite in the chain
        DummyDynamic head = new DummyDynamic("head");

        // tail – a DynamicConverter that follows the composite in the chain
        DummyDynamic tail = new DummyDynamic("tail");

        // link the chain: head -> composite -> tail
        head.setNext(composite);
        composite.setNext(tail);
        // (leaf is *not* linked via setNext; it is reached through the composite's child)

        // ----- exercise -------------------------------------------------------
        ConverterUtil.startConverters(head);

        // ----- verify ---------------------------------------------------------
        // every converter must have been started
        assertTrue("head should be started", head.started);
        assertTrue("leaf should be started", leaf.started);
        assertTrue("composite should be started", composite.started);
        assertTrue("tail should be started", tail.started);

        // leaf must be started *before* its composite parent.
        // The Dummy* classes record the start order in a static counter.
        assertTrue("leaf must start before composite",
                leaf.startOrder < composite.startOrder);
    }

    // -------------------------------------------------------------------------
    // Helper concrete converter implementations used only for this test.
    // -------------------------------------------------------------------------

    /** Simple {@link DynamicConverter} that records when {@code start()} is called. */
    private static class DummyDynamic extends DynamicConverter<String> {
        final String name;
        boolean started = false;
        int startOrder = -1;

        DummyDynamic(String name) {
            this.name = name;
        }

        @Override
        public void start() {
            started = true;
            startOrder = OrderRecorder.next();
        }

        @Override
        public String convert(String event) {
            return null; // not used in this test
        }
    }

    /** {@link CompositeConverter} that holds a child converter and records start order. */
    private static class DummyComposite extends CompositeConverter<String> {
        final String name;
        boolean started = false;
        int startOrder = -1;

        DummyComposite(String name, Converter<String> child) {
            this.name = name;
            // CompositeConverter defines a protected field `childConverter`.
            this.childConverter = child;
        }

        @Override
        public void start() {
            started = true;
            startOrder = OrderRecorder.next();
        }

        @Override
        public String convert(String event) {
            return null; // not used in this test
        }

        /**
         * Required abstract method from {@link CompositeConverter}.
         * For the purpose of this test the implementation can be trivial.
         */
        @Override
        protected String transform(String event, String in) {
            // No transformation needed for the test; simply return the input.
            return in;
        }
    }

    /** Utility to give each {@code start()} call a monotonically increasing number. */
    private static class OrderRecorder {
        private static int counter = 0;

        static synchronized int next() {
            return ++counter;
        }
    }
}
