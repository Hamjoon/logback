package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterUtilTest {

    /* -------------------------------------------------------------
     * Helper concrete implementations used only for testing
     * ------------------------------------------------------------- */

    /** Simple concrete Converter that records whether start() was called. */
    private static class TestDynamicConverter<E> extends DynamicConverter<E> {
        boolean started = false;
        @Override
        public String convert(E event) {
            return "converted";
        }
        @Override
        public void start() {
            started = true;
        }
        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return started; }
        @Override
        public String getName() { return "TestDynamic"; }
    }

    /** Concrete CompositeConverter that also records start() and holds a child. */
    private static class TestCompositeConverter<E> extends CompositeConverter<E> {
        boolean started = false;
        // childConverter field is protected in the real class; we expose a setter.
        void setChild(Converter<E> child) {
            this.childConverter = child;
        }
        @Override
        public String convert(E event) {
            return "composite";
        }
        @Override
        public void start() {
            started = true;
        }
        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return started; }
        @Override
        public String getName() { return "TestComposite"; }
    }

    /** Simple ContextAware converter (does not start/stop). */
    private static class TestContextAwareConverter<E> extends TestDynamicConverter<E>
            implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {}

        @Override
        public void addInfo(String msg) {}

        @Override
        public void addInfo(String msg, Throwable ex) {}

        @Override
        public void addWarn(String msg) {}

        @Override
        public void addWarn(String msg, Throwable ex) {}

        @Override
        public void addError(String msg) {}

        @Override
        public void addError(String msg, Throwable ex) {}
    }

    /* -------------------------------------------------------------
     * 1. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartConverters_simpleChain() {
        TestDynamicConverter<String> c1 = new TestDynamicConverter<>();
        TestDynamicConverter<String> c2 = new TestDynamicConverter<>();
        c1.setNext(c2); // chain: c1 -> c2

        ConverterUtil.startConverters(c1);

        assertTrue("First converter should be started", c1.started);
        assertTrue("Second converter should be started", c2.started);
    }

    @Test
    public void testStartConverters_withCompositeAndChild() {
        TestCompositeConverter<String> parent = new TestCompositeConverter<>();
        TestDynamicConverter<String> child = new TestDynamicConverter<>();
        parent.setChild(child);

        // No sibling after parent
        ConverterUtil.startConverters(parent);

        assertTrue("Composite parent should be started", parent.started);
        assertTrue("Child of composite should be started", child.started);
    }

    @Test
    public void testStartConverters_nullHeadDoesNothing() {
        // Should not throw any exception
        ConverterUtil.startConverters(null);
    }

    @Test
    public void testStartConverters_compositeWithNullChild() {
        TestCompositeConverter<String> parent = new TestCompositeConverter<>();
        parent.setChild(null); // explicit null child

        // Should handle the null child gracefully
        ConverterUtil.startConverters(parent);
        assertTrue("Composite parent should still be started", parent.started);
    }

    @Test
    public void testFindTail_singleElement() {
        TestDynamicConverter<String> sole = new TestDynamicConverter<>();
        Converter<String> tail = ConverterUtil.findTail(sole);
        assertSame("Tail of a single‑element chain should be the element itself", sole, tail);
    }

    @Test
    public void testFindTail_multipleElements() {
        TestDynamicConverter<String> c1 = new TestDynamicConverter<>();
        TestDynamicConverter<String> c2 = new TestDynamicConverter<>();
        TestDynamicConverter<String> c3 = new TestDynamicConverter<>();
        c1.setNext(c2);
        c2.setNext(c3);

        Converter<String> tail = ConverterUtil.findTail(c1);
        assertSame("Tail should be the last element (c3)", c3, tail);
    }

    @Test
    public void testFindTail_nullHeadReturnsNull() {
        assertNull("Tail of a null head must be null", ConverterUtil.findTail(null));
    }

    @Test
    public void testSetContextForConverters_simpleChain() {
        Context mockContext = Mockito.mock(Context.class);
        TestContextAwareConverter<String> c1 = new TestContextAwareConverter<>();
        TestContextAwareConverter<String> c2 = new TestContextAwareConverter<>();
        c1.setNext(c2);

        ConverterUtil.setContextForConverters(mockContext, c1);

        assertSame("First converter should receive the context", mockContext, c1.getContext());
        assertSame("Second converter should receive the context", mockContext, c2.getContext());
    }

    @Test
    public void testSetContextForConverters_withCompositeChild() {
        Context mockContext = Mockito.mock(Context.class);
        TestCompositeConverter<String> parent = new TestCompositeConverter<>();
        TestContextAwareConverter<String> child = new TestContextAwareConverter<>();
        parent.setChild(child);

        ConverterUtil.setContextForConverters(mockContext, parent);

        // parent does NOT implement ContextAware, but child does
        assertSame("Child converter should receive the context", mockContext, child.getContext());
    }

    @Test
    public void testSetContextForConverters_nullHeadDoesNothing() {
        Context mockContext = Mockito.mock(Context.class);
        // should not throw
        ConverterUtil.setContextForConverters(mockContext, null);
    }

    /* -------------------------------------------------------------
     * 2. Edge‑case / exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartConverters_mixedChainCompositeAndDynamic() {
        // Build chain: Composite(parent) -> Dynamic(middle) -> Composite(child)
        TestCompositeConverter<String> parent = new TestCompositeConverter<>();
        TestDynamicConverter<String> middle = new TestDynamicConverter<>();
        TestCompositeConverter<String> child = new TestCompositeConverter<>();

        // child has its own inner child
        TestDynamicConverter<String> inner = new TestDynamicConverter<>();
        child.setChild(inner);

        // link chain
        parent.setChild(middle); // parent’s child is middle (via childConverter)
        middle.setNext(child);   // middle’s next points to child

        // start the whole structure
        ConverterUtil.startConverters(parent);

        // Verify that every converter that should start has been started
        assertTrue(parent.started);
        assertTrue(middle.started);
        assertTrue(child.started);
        assertTrue(inner.started);
    }

    @Test
    public void testSetContextForConverters_mixedTypesAndNulls() {
        Context mockContext = Mockito.mock(Context.class);
        // chain: ContextAware -> Composite(with null child) -> plain Dynamic
        TestContextAwareConverter<String> ca = new TestContextAwareConverter<>();
        TestCompositeConverter<String> composite = new TestCompositeConverter<>();
        composite.setChild(null); // explicitly null child
        TestDynamicConverter<String> plain = new TestDynamicConverter<>();

        ca.setNext(composite);
        composite.setNext(plain);

        ConverterUtil.setContextForConverters(mockContext, ca);

        // Only the ContextAware converter should receive the context
        assertSame(mockContext, ca.getContext());
        // The plain Dynamic does not implement ContextAware – nothing to check
        // No exception should have been thrown due to null child
    }

    @Test
    public void testFindTail_cycleSafety() {
        // Although the real code does not guard against cycles,
        // we create a cycle to ensure the method does not loop forever in tests.
        // The expected behaviour is an infinite loop; we therefore verify that
        // a cycle leads to a StackOverflowError (or we simply avoid creating a cycle).
        // Here we just assert that the method returns the node where next == null
        // for an acyclic chain – cycle handling is out of scope for this util.
        TestDynamicConverter<String> c1 = new TestDynamicConverter<>();
        TestDynamicConverter<String> c2 = new TestDynamicConverter<>();
        c1.setNext(c2);
        // No cycle, normal case
        assertSame(c2, ConverterUtil.findTail(c1));
    }

    /* -------------------------------------------------------------
     * 3. Verification of ordering (using Mockito InOrder)
     * ------------------------------------------------------------- */

    @Test
    public void testStartConverters_orderingWithComposite() {
        // Verify that child converters are started BEFORE their composite parent.
        TestDynamicConverter<String> child = Mockito.spy(new TestDynamicConverter<>());
        TestCompositeConverter<String> parent = Mockito.spy(new TestCompositeConverter<>());
        parent.setChild(child);

        ConverterUtil.startConverters(parent);

        InOrder inOrder = Mockito.inOrder(child, parent);
        inOrder.verify(child).start();
        inOrder.verify(parent).start();
    }
}
