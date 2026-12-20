package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterUtil_startConverters_1_SBDTest {

    // Simple DynamicConverter that records whether start() was invoked
    private static class TestDynamicConverter<E> extends DynamicConverter<E> {
        boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public String convert(E event) {
            return null; // not relevant for this test
        }
    }

    // Simple CompositeConverter that records start() and holds a child converter
    private static class TestCompositeConverter<E> extends CompositeConverter<E> {
        boolean started = false;
        final TestDynamicConverter<E> child;

        TestCompositeConverter(TestDynamicConverter<E> child) {
            this.child = child;
            // CompositeConverter defines a protected field `childConverter`
            this.childConverter = child;
        }

        @Override
        public void start() {
            started = true;
        }

        // CompositeConverter requires this abstract method
        @Override
        protected String transform(E event, String in) {
            return null; // not relevant for this test
        }
    }

    @Test
    public void testStartConverters() {
        // Build a chain: composite -> leafDynamic
        TestDynamicConverter<String> leaf = new TestDynamicConverter<>();
        TestDynamicConverter<String> child = new TestDynamicConverter<>();
        TestCompositeConverter<String> composite = new TestCompositeConverter<>(child);

        // Link the composite's next to the leaf dynamic converter
        composite.setNext(leaf);

        // Invoke the method under test
        ConverterUtil.startConverters(composite);

        // Verify that start() was called on every converter in the chain
        assertTrue("CompositeConverter should have been started", composite.started);
        assertTrue("Child DynamicConverter of Composite should have been started", child.started);
        assertTrue("Leaf DynamicConverter should have been started", leaf.started);

        // Also verify that a null head does not cause any exception
        ConverterUtil.startConverters(null);
    }
}
