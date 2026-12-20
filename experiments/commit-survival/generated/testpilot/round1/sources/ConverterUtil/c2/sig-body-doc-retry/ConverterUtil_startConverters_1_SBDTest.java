package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterUtil_startConverters_1_SBDTest {

    // Simple concrete DynamicConverter that records whether start() was invoked.
    private static class TestDynamicConverter extends DynamicConverter<String> {
        boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        // The following methods are abstract in the super‑class but are not needed for this test.
        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public void setContextAware(ContextAware ca) { /* no‑op */ }

        @Override
        public String convert(String event) { return null; }
    }

    // Simple concrete CompositeConverter that records whether start() was invoked
    // and allows us to set a child converter.
    private static class TestCompositeConverter extends CompositeConverter<String> {
        boolean started = false;

        // expose the protected field so we can assign a child in the test
        void setChild(TestDynamicConverter child) {
            this.childConverter = child;
        }

        @Override
        public void start() {
            started = true;
        }

        // CompositeConverter requires an implementation of the abstract transform method.
        @Override
        public String transform(String event, String in) {
            // Not needed for this test – simply return the input unchanged.
            return in;
        }

        // The following methods are abstract in the super‑class but are not needed for this test.
        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public void setContextAware(ContextAware ca) { /* no‑op */ }

        @Override
        public String convert(String event) { return null; }
    }

    @Test
    public void testStartConverters() {
        // Build a chain:
        // head (Composite) -> next (Dynamic)
        // Composite has a child (Dynamic)
        TestCompositeConverter head = new TestCompositeConverter();

        TestDynamicConverter childOfComposite = new TestDynamicConverter();
        head.setChild(childOfComposite);

        TestDynamicConverter nextInChain = new TestDynamicConverter();
        head.setNext(nextInChain); // head.next points to nextInChain

        // Ensure none have been started yet
        assertFalse(head.started);
        assertFalse(childOfComposite.started);
        assertFalse(nextInChain.started);

        // Invoke the method under test
        ConverterUtil.startConverters(head);

        // Verify that start() was called on every converter in the structure
        assertTrue("Composite converter should be started", head.started);
        assertTrue("Child converter of composite should be started", childOfComposite.started);
        assertTrue("Next converter in the chain should be started", nextInChain.started);
    }
}
