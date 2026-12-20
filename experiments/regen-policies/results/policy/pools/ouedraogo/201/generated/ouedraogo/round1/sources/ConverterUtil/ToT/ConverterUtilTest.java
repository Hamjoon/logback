package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ConverterUtilTest {

    /*** -----------------------------------------------------------------
     *  Helper stub implementations
     *  ----------------------------------------------------------------- */

    /** Minimal Context implementation – only records the name; everything else
     *  is a no‑op or returns a safe default. */
    private static class StubContext implements Context {
        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple DynamicConverter that records whether {@code start()} has been called. */
    private static class TestDynamicConverter<E> extends DynamicConverter<E> {
        boolean started = false;

        @Override public String convert(E event) { return ""; }

        @Override public void start() {
            started = true;
        }
    }

    /** Simple CompositeConverter that holds a child converter and records start calls. */
    private static class TestCompositeConverter<E> extends CompositeConverter<E> {
        boolean started = false;
        /** The field is package‑private in the original library; we expose it with the same name
         *  so that {@code ConverterUtil} can access it directly. */
        Converter<E> childConverter;

        TestCompositeConverter() { }

        TestCompositeConverter(Converter<E> child) {
            this.childConverter = child;
        }

        @Override public String convert(E event) { return ""; }

        @Override public void start() {
            started = true;
        }
    }

    /** Converter that also implements {@link ContextAware} so we can verify context propagation. */
    private static class ContextAwareConverter<E> extends TestDynamicConverter<E> implements ContextAware {
        private Context receivedContext = null;

        @Override public void setContext(Context context) {
            this.receivedContext = context;
        }

        @Override public Context getContext() {
            return receivedContext;
        }

        // The remaining ContextAware methods are not needed for the tests.
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
    }

    /*** -----------------------------------------------------------------
     *  Tests for startConverters
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartConverters_RecursiveAndLinear() {
        // Build a chain:
        //  d1 -> c1(child=d2) -> d3
        TestDynamicConverter<String> d1 = new TestDynamicConverter<>();
        TestCompositeConverter<String> c1 = new TestCompositeConverter<>(new TestDynamicConverter<>());
        TestDynamicConverter<String> d3 = new TestDynamicConverter<>();

        // Link the linear part
        d1.setNext(c1);
        c1.setNext(d3);

        // Execute the method under test
        ConverterUtil.startConverters(d1);

        // Verify that every DynamicConverter (including the child of the composite) was started
        assertTrue("First dynamic converter should be started", d1.started);
        assertTrue("Composite converter should be started", c1.started);
        // The child inside the composite is the second element in c1.childConverter
        TestDynamicConverter<String> d2 = (TestDynamicConverter<String>) c1.childConverter;
        assertTrue("Child dynamic converter inside composite should be started", d2.started);
        assertTrue("Last dynamic converter should be started", d3.started);
    }

    @Test
    public void testStartConverters_NullHeadDoesNothing() {
        // Passing null must not throw any exception
        ConverterUtil.startConverters(null);
        // Nothing to assert – the test will fail if an exception is thrown
    }

    /*** -----------------------------------------------------------------
     *  Tests for findTail
     *  ----------------------------------------------------------------- */
    @Test
    public void testFindTail_MultipleElements() {
        TestDynamicConverter<Integer> first = new TestDynamicConverter<>();
        TestDynamicConverter<Integer> second = new TestDynamicConverter<>();
        TestDynamicConverter<Integer> third = new TestDynamicConverter<>();

        first.setNext(second);
        second.setNext(third);

        Converter<Integer> tail = ConverterUtil.findTail(first);
        assertSame("Tail should be the third converter", third, tail);
    }

    @Test
    public void testFindTail_SingleElement() {
        TestDynamicConverter<Integer> only = new TestDynamicConverter<>();
        Converter<Integer> tail = ConverterUtil.findTail(only);
        assertSame("Tail of a single‑node chain is the node itself", only, tail);
    }

    @Test
    public void testFindTail_NullHeadReturnsNull() {
        assertNull("Tail of a null head must be null", ConverterUtil.findTail(null));
    }

    /*** -----------------------------------------------------------------
     *  Tests for setContextForConverters
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetContextForConverters_PropagationThroughChainAndComposite() {
        StubContext ctx = new StubContext();
        ctx.setName("testContext");

        // Build a chain:
        //  ca1 (ContextAware) -> comp (Composite with child ca2) -> d3 (non‑ContextAware)
        ContextAwareConverter<String> ca1 = new ContextAwareConverter<>();
        TestCompositeConverter<String> comp = new TestCompositeConverter<>(new ContextAwareConverter<>());
        TestDynamicConverter<String> d3 = new TestDynamicConverter<>();

        ca1.setNext(comp);
        comp.setNext(d3);

        // Run the method under test
        ConverterUtil.setContextForConverters(ctx, ca1);

        // Verify that both ContextAware converters received the context
        assertSame("First ContextAware converter should receive the context", ctx, ca1.getContext());

        ContextAwareConverter<String> ca2 = (ContextAwareConverter<String>) comp.childConverter;
        assertSame("Child ContextAware converter inside composite should receive the context", ctx, ca2.getContext());

        // d3 does not implement ContextAware – there is nothing to assert for it
        // (ensuring no exception was thrown is sufficient)
    }

    @Test
    public void testSetContextForConverters_NullHeadDoesNothing() {
        // Ensure that passing a null head does not raise an exception
        ConverterUtil.setContextForConverters(new StubContext(), null);
    }
}
