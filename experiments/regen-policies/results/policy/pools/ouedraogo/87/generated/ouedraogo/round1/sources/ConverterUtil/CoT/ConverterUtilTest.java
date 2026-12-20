package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConverterUtil}.
 *
 * The tests use lightweight concrete subclasses of the abstract
 * {@link Converter}, {@link DynamicConverter} and {@link CompositeConverter}
 * classes that exist in the same package.  No external mocking framework is
 * used – the test doubles are real objects created in the test file.
 */
public class ConverterUtilTest {

    /* ==========================================================
       1.  Public methods of ConverterUtil (signatures)
       ==========================================================
       public static <E> void startConverters(Converter<E> head)
       public static <E> Converter<E> findTail(Converter<E> head)
       public static <E> void setContextForConverters(Context context, Converter<E> head)
    */

    /* ==========================================================
       2.  Helper test doubles
       ========================================================== */

    /** Minimal {@link Context} implementation used only for testing. */
    private static class SimpleContext implements Context {
        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** A concrete {@link DynamicConverter} that records whether {@code start()} was called. */
    private static class TestDynamicConverter<E> extends DynamicConverter<E> {
        boolean started = false;

        @Override
        public String convert(E event) { return null; }

        @Override
        public void start() {
            started = true;
        }
    }

    /** A concrete {@link CompositeConverter} that records {@code start()} and holds a child converter. */
    private static class TestCompositeConverter<E> extends CompositeConverter<E> {
        boolean started = false;
        Converter<E> childConverter;   // package‑private field – mimics the real implementation

        TestCompositeConverter(Converter<E> child) {
            this.childConverter = child;
        }

        @Override
        public String convert(E event) { return null; }

        @Override
        public void start() {
            started = true;
        }
    }

    /** A converter that implements {@link ContextAware} so we can verify context propagation. */
    private static class TestContextAwareConverter<E> extends Converter<E> implements ContextAware {
        private Context context;
        boolean started = false;   // reused for start‑tracking when we also make it a DynamicConverter

        @Override public String convert(E event) { return null; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // make it a DynamicConverter so startConverters will call start()
        @Override public void start() { started = true; }
    }

    /* ==========================================================
       3.  Basic functionality tests
       ========================================================== */

    @Test
    public void testStartConverters_SimpleChain() {
        TestDynamicConverter<Object> first = new TestDynamicConverter<>();
        TestDynamicConverter<Object> second = new TestDynamicConverter<>();
        first.setNext(second);               // build a 2‑element chain

        ConverterUtil.startConverters(first);

        assertTrue("first converter should be started", first.started);
        assertTrue("second converter should be started", second.started);
    }

    @Test
    public void testStartConverters_WithComposite() {
        TestDynamicConverter<Object> leaf = new TestDynamicConverter<>();
        TestCompositeConverter<Object> composite = new TestCompositeConverter<>(leaf);
        TestDynamicConverter<Object> afterComposite = new TestDynamicConverter<>();

        composite.setNext(afterComposite);   // composite -> afterComposite
        // head of the whole chain
        ConverterUtil.startConverters(composite);

        assertTrue("composite should be started", composite.started);
        assertTrue("leaf (child of composite) should be started", leaf.started);
        assertTrue("converter after composite should be started", afterComposite.started);
    }

    @Test
    public void testFindTail_SingleElement() {
        TestDynamicConverter<Object> head = new TestDynamicConverter<>();
        assertSame("Tail of a single‑element chain must be the element itself",
                head, ConverterUtil.findTail(head));
    }

    @Test
    public void testFindTail_MultipleElements() {
        TestDynamicConverter<Object> first = new TestDynamicConverter<>();
        TestDynamicConverter<Object> second = new TestDynamicConverter<>();
        TestDynamicConverter<Object> third = new TestDynamicConverter<>();

        first.setNext(second);
        second.setNext(third);

        assertSame("Tail must be the last element in the chain",
                third, ConverterUtil.findTail(first));
    }

    @Test
    public void testFindTail_NullHead() {
        assertNull("Tail of a null head must be null", ConverterUtil.findTail(null));
    }

    @Test
    public void testSetContextForConverters_SimpleChain() {
        SimpleContext ctx = new SimpleContext();
        TestContextAwareConverter<Object> first = new TestContextAwareConverter<>();
        TestContextAwareConverter<Object> second = new TestContextAwareConverter<>();

        first.setNext(second);
        ConverterUtil.setContextForConverters(ctx, first);

        assertSame("First converter should receive the context", ctx, first.getContext());
        assertSame("Second converter should receive the context", ctx, second.getContext());
    }

    @Test
    public void testSetContextForConverters_WithComposite() {
        SimpleContext ctx = new SimpleContext();
        TestContextAwareConverter<Object> leaf = new TestContextAwareConverter<>();
        TestCompositeConverter<Object> composite = new TestCompositeConverter<>(leaf);
        TestContextAwareConverter<Object> afterComposite = new TestContextAwareConverter<>();

        composite.setNext(afterComposite);
        ConverterUtil.setContextForConverters(ctx, composite);

        assertSame("Composite (as ContextAware) should receive the context", ctx, composite.getContext());
        assertSame("Leaf (child of composite) should receive the context", ctx, leaf.getContext());
        assertSame("Converter after composite should receive the context", ctx, afterComposite.getContext());
    }

    /* ==========================================================
       4.  Edge‑case and exception tests
       ========================================================== */

    @Test
    public void testStartConverters_NullHeadDoesNothing() {
        // Should not throw NPE
        ConverterUtil.startConverters(null);
    }

    @Test
    public void testSetContextForConverters_NullContextIsPropagated() {
        TestContextAwareConverter<Object> conv = new TestContextAwareConverter<>();
        ConverterUtil.setContextForConverters(null, conv);
        assertNull("Converter should have a null context after propagation", conv.getContext());
    }

    @Test
    public void testSetContextForConverters_CompositeWithNullChild() {
        SimpleContext ctx = new SimpleContext();
        TestCompositeConverter<Object> composite = new TestCompositeConverter<>(null); // child = null
        ConverterUtil.setContextForConverters(ctx, composite);
        // No exception – just ensures the method safely skips a null child
        assertSame("Composite itself should receive the context", ctx, composite.getContext());
    }

    @Test(expected = RuntimeException.class)
    public void testStartConverters_PropagatesRuntimeException() {
        // Converter whose start() throws a RuntimeException
        class ExplodingConverter<E> extends DynamicConverter<E> {
            @Override public String convert(E event) { return null; }
            @Override public void start() { throw new RuntimeException("boom"); }
        }

        ExplodingConverter<Object> bad = new ExplodingConverter<>();
        // The utility should let the exception bubble up
        ConverterUtil.startConverters(bad);
    }

    @Test
    public void testFindTail_ChainWithNullNextMidway() {
        TestDynamicConverter<Object> first = new TestDynamicConverter<>();
        TestDynamicConverter<Object> second = new TestDynamicConverter<>();
        TestDynamicConverter<Object> third = new TestDynamicConverter<>();

        first.setNext(second);
        // deliberately break the chain
        second.setNext(null);
        // third is not linked – should be ignored
        assertSame("Tail should be the second element, because the chain ends there",
                second, ConverterUtil.findTail(first));
    }

    /* ==========================================================
       5.  Additional sanity checks
       ========================================================== */

    @Test
    public void testStartConverters_MixedTypes() {
        // Mix a ContextAware DynamicConverter, a Composite, and a plain Converter
        TestContextAwareConverter<Object> ctxAware = new TestContextAwareConverter<>();
        TestDynamicConverter<Object> dyn = new TestDynamicConverter<>();
        TestCompositeConverter<Object> comp = new TestCompositeConverter<>(dyn);
        ctxAware.setNext(comp);

        ConverterUtil.startConverters(ctxAware);

        assertTrue("Context‑aware converter (also Dynamic) should be started", ctxAware.started);
        assertTrue("Composite should be started", comp.started);
        assertTrue("Child dynamic converter should be started", dyn.started);
    }
}
