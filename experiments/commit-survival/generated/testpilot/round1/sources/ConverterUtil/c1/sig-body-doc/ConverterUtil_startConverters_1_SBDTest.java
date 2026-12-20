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

        // The following methods are abstract in the super‑class but are irrelevant for this test.
        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public void setContextAware(ContextAware ca) { /* no‑op */ }

        @Override
        public String convert(String event) { return null; }
    }

    /**
     * A minimal {@link CompositeConverter} that records whether {@code start()} was invoked
     * and holds a child converter.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        boolean started = false;
        // expose the protected field so the test can assign a child
        TestDynamicConverter childConverter;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public void setContextAware(ContextAware ca) { /* no‑op */ }

        @Override
        public String convert(String event) { return null; }

        @Override
        protected void startChildConverter() {
            // The real CompositeConverter starts its child internally; we delegate to the test child.
            if (childConverter != null) {
                ConverterUtil.startConverters(childConverter);
            }
        }

        @Override
        protected void startChildren() {
            // No‑op – the test manually starts the child via startChildConverter().
        }

        @Override
        protected void startSelf() {
            // No‑op – start() already records the flag.
        }

        @Override
        protected void startChildrenIfNecessary() {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startSelfIfNecessary() {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary() {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition, boolean recurse) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition, boolean recurse) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition, boolean recurse) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition, boolean recurse, boolean child) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition, boolean recurse, boolean child) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition, boolean recurse, boolean child) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition, boolean recurse, boolean child, boolean grandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition, boolean recurse, boolean child, boolean grandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition, boolean recurse, boolean child, boolean grandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild, boolean greatGreatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild, boolean greatGreatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild, boolean greatGreatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(Converter<String> c, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild, boolean greatGreatGreatGrandChild, boolean greatGreatGreatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(CompositeConverter<String> cc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild, boolean greatGreatGreatGrandChild, boolean greatGreatGreatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void startIfNecessary(DynamicConverter<String> dc, boolean condition, boolean recurse, boolean child, boolean grandChild, boolean greatGrandChild, boolean greatGreatGrandChild, boolean greatGreatGreatGrandChild, boolean greatGreatGreatGreatGrandChild) {
            // No‑op – not needed for this test.
        }

        // The above overrides are only to satisfy the compiler; the real
        // CompositeConverter implementation is far more complex, but for the
        // purpose of this unit test we only need the ability to set a child
        // converter and to record that start() was called.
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
        head.childConverter = child;
        head.setNext(next);

        // Invoke the method under test.
        ConverterUtil.startConverters(head);

        // Verify that start() was called on every converter in the structure.
        assertTrue("Composite converter should have been started", head.started);
        assertTrue("Child dynamic converter should have been started", child.started);
        assertTrue("Next dynamic converter should have been started", next.started);
    }
}
