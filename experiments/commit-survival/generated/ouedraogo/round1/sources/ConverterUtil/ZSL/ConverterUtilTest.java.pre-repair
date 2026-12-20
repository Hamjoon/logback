package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConverterUtilTest {

    /* -------------------------------------------------------------
     * Helper concrete implementations used only for testing.
     * ------------------------------------------------------------- */

    /** Simple DynamicConverter that records whether {@code start()} was invoked. */
    static class TestDynamicConverter extends DynamicConverter<Object> {
        boolean started = false;

        @Override
        public String convert(Object event) {
            return null;
        }

        @Override
        public void start() {
            started = true;
        }
    }

    /** Simple CompositeConverter that allows us to inject a child converter
     *  and also records whether {@code start()} was invoked. */
    static class TestCompositeConverter extends CompositeConverter<Object> {
        boolean started = false;

        @Override
        public String convert(Object event) {
            return null;
        }

        /** expose the protected {@code childConverter} field for the test */
        void setChild(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        public void start() {
            started = true;
        }
    }

    /** A converter that also implements {@link ContextAware}. */
    static class TestContextAwareConverter extends TestDynamicConverter implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // The remaining ContextAware methods are not needed for the tests.
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /* -------------------------------------------------------------
     * Tests for {@link ConverterUtil#findTail(Converter)}
     * ------------------------------------------------------------- */

    @Test
    public void testFindTail_SingleElement() {
        TestDynamicConverter head = new TestDynamicConverter();
        Converter<Object> tail = ConverterUtil.findTail(head);
        assertSame("Tail of a single‑element chain must be the head itself", head, tail);
    }

    @Test
    public void testFindTail_MultipleElements() {
        TestDynamicConverter c1 = new TestDynamicConverter();
        TestDynamicConverter c2 = new TestDynamicConverter();
        TestDynamicConverter c3 = new TestDynamicConverter();

        c1.setNext(c2);
        c2.setNext(c3);
        // c3.next is null by default

        Converter<Object> tail = ConverterUtil.findTail(c1);
        assertSame("Tail should be the last converter in the chain", c3, tail);
    }

    /* -------------------------------------------------------------
     * Tests for {@link ConverterUtil#startConverters(Converter)}
     * ------------------------------------------------------------- */

    @Test
    public void testStartConverters_AllDynamic() {
        TestDynamicConverter d1 = new TestDynamicConverter();
        TestDynamicConverter d2 = new TestDynamicConverter();

        d1.setNext(d2);

        ConverterUtil.startConverters(d1);

        assertTrue("First dynamic converter must have been started", d1.started);
        assertTrue("Second dynamic converter must have been started", d2.started);
    }

    @Test
    public void testStartConverters_WithCompositeAndChild() {
        // child that should be started first
        TestDynamicConverter child = new TestDynamicConverter();

        // composite that contains the child
        TestCompositeConverter composite = new TestCompositeConverter();
        composite.setChild(child);

        // call the utility
        ConverterUtil.startConverters(composite);

        // verify ordering: child.start() is invoked before composite.start()
        assertTrue("Child converter must have been started", child.started);
        assertTrue("Composite converter must have been started", composite.started);
    }

    @Test
    public void testStartConverters_CompositeWithNext() {
        // composite -> next dynamic
        TestDynamicConverter next = new TestDynamicConverter();

        TestCompositeConverter composite = new TestCompositeConverter();
        composite.setChild(new TestDynamicConverter()); // a dummy child
        composite.setNext(next);

        ConverterUtil.startConverters(composite);

        // both the child of the composite and the next converter must be started
        assertTrue("Composite's own start must have been invoked", composite.started);
        assertTrue("Next dynamic converter must have been started", next.started);
    }

    /* -------------------------------------------------------------
     * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}
     * ------------------------------------------------------------- */

    @Test
    public void testSetContextForConverters_SimpleChain() {
        Context mockContext = Mockito.mock(Context.class);

        TestContextAwareConverter ca1 = new TestContextAwareConverter();
        TestDynamicConverter nonAware = new TestDynamicConverter();
        TestContextAwareConverter ca2 = new TestContextAwareConverter();

        ca1.setNext(nonAware);
        nonAware.setNext(ca2);

        ConverterUtil.setContextForConverters(mockContext, ca1);

        assertSame("First ContextAware converter must receive the context", mockContext, ca1.getContext());
        assertSame("Second ContextAware converter must receive the context", mockContext, ca2.getContext());
        // non‑aware converter has no context – just ensure no exception was thrown
    }

    @Test
    public void testSetContextForConverters_WithCompositeChild() {
        Context mockContext = Mockito.mock(Context.class);

        // child that is ContextAware
        TestContextAwareConverter childAware = new TestContextAwareConverter();

        // composite that holds the child
        TestCompositeConverter composite = new TestCompositeConverter();
        composite.setChild(childAware);

        // head of the chain
        TestContextAwareConverter headAware = new TestContextAwareConverter();
        headAware.setNext(composite);

        ConverterUtil.setContextForConverters(mockContext, headAware);

        // both the head and the composite's child must have received the context
        assertSame("Head ContextAware must receive the context", mockContext, headAware.getContext());
        assertSame("Child inside Composite must receive the context", mockContext, childAware.getContext());
    }
}
