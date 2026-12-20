package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConverterUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal usage of each public method.</li>
 *   <li>Edge cases such as {@code null} arguments and single‑element chains.</li>
 *   <li>Correct handling of {@link CompositeConverter} and {@link DynamicConverter}
 *       hierarchies, including the propagation of {@code start()} and {@code setContext()}
 *       calls.</li>
 * </ul>
 *
 * Only classes that appear in the supplied source or the listed public APIs are used.
 * No mocking frameworks are employed – real objects are instantiated via concrete
 * test‑specific subclasses defined below.
 */
public class ConverterUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper test implementations                                            */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – enough for the tests. */
    private static class SimpleContext implements Context {
        private String name;
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link DynamicConverter} that records whether {@code start()} was invoked. */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        boolean started = false;

        @Override
        public String convert(String event) {
            return event;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {}
    }

    /** Simple {@link CompositeConverter} that records {@code start()} and holds a child. */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        boolean started = false;

        @Override
        public String convert(String event) {
            return event;
        }

        @Override
        public void start() {
            started = true;
            // In real CompositeConverter the start() method also starts the child,
            // but for the purpose of the test we let {@link ConverterUtil#startConverters}
            // drive the recursion.
        }

        @Override
        public void stop() {}
    }

    /** Converter that also implements {@link ContextAware} – records the injected Context. */
    private static class TestContextAwareConverter extends TestDynamicConverter implements ContextAware {
        private Context injectedContext;

        @Override
        public void setContext(Context context) {
            this.injectedContext = context;
        }

        @Override
        public Context getContext() {
            return injectedContext;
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

    /* --------------------------------------------------------------------- */
    /* 1. Tests for startConverters                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void startConverters_singleDynamic() {
        TestDynamicConverter dyn = new TestDynamicConverter();
        ConverterUtil.startConverters(dyn);
        assertTrue("DynamicConverter.start() should have been called", dyn.started);
    }

    @Test
    public void startConverters_compositeWithChild() {
        // parent composite
        TestCompositeConverter parent = new TestCompositeConverter();
        // child dynamic
        TestDynamicConverter child = new TestDynamicConverter();
        // attach child to the composite (protected field)
        parent.childConverter = child;

        ConverterUtil.startConverters(parent);

        assertTrue("CompositeConverter.start() should have been called", parent.started);
        assertTrue("Child DynamicConverter.start() should have been called", child.started);
    }

    @Test
    public void startConverters_nullHeadDoesNotThrow() {
        // should be a no‑op, not a NullPointerException
        ConverterUtil.startConverters(null);
    }

    @Test
    public void startConverters_chainWithMixedTypes() {
        // Build chain: Composite -> Dynamic (child of composite) -> ContextAware Dynamic
        TestCompositeConverter comp = new TestCompositeConverter();
        TestDynamicConverter dyn1 = new TestDynamicConverter();
        TestContextAwareConverter dyn2 = new TestContextAwareConverter();

        // compose the chain
        comp.childConverter = dyn1;          // child of composite
        comp.setNext(dyn2);                  // next after composite
        dyn1.setNext(null);
        dyn2.setNext(null);

        ConverterUtil.startConverters(comp);

        assertTrue(comp.started);
        assertTrue(dyn1.started);
        assertTrue(dyn2.started);
    }

    /* --------------------------------------------------------------------- */
    /* 2. Tests for findTail                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void findTail_multipleElements() {
        TestDynamicConverter a = new TestDynamicConverter();
        TestDynamicConverter b = new TestDynamicConverter();
        TestDynamicConverter c = new TestDynamicConverter();

        a.setNext(b);
        b.setNext(c);
        c.setNext(null);

        Converter<?> tail = ConverterUtil.findTail(a);
        assertSame("Tail should be the last element (c)", c, tail);
    }

    @Test
    public void findTail_singleElement() {
        TestDynamicConverter only = new TestDynamicConverter();
        only.setNext(null);
        assertSame("Tail of a single‑element chain is the element itself",
                only, ConverterUtil.findTail(only));
    }

    @Test
    public void findTail_nullHeadReturnsNull() {
        assertNull("Tail of a null head must be null", ConverterUtil.findTail(null));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Tests for setContextForConverters                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void setContextForConverters_simpleContextAware() {
        SimpleContext ctx = new SimpleContext();
        TestContextAwareConverter ca = new TestContextAwareConverter();

        ConverterUtil.setContextForConverters(ctx, ca);
        assertSame("Context should be injected into the ContextAware converter",
                ctx, ca.getContext());
    }

    @Test
    public void setContextForConverters_compositeWithChildContextAware() {
        SimpleContext ctx = new SimpleContext();

        // Composite that holds a ContextAware child
        TestCompositeConverter comp = new TestCompositeConverter();
        TestContextAwareConverter childCA = new TestContextAwareConverter();

        comp.childConverter = childCA;   // the child inside the composite
        comp.setNext(null);
        childCA.setNext(null);

        ConverterUtil.setContextForConverters(ctx, comp);

        // Composite itself does not implement ContextAware, only the child does
        assertSame("Child ContextAware converter should receive the context",
                ctx, childCA.getContext());
    }

    @Test
    public void setContextForConverters_chainMixedTypes() {
        SimpleContext ctx = new SimpleContext();

        // Build chain:
        // 1) ContextAware Dynamic
        // 2) Composite (no ContextAware) with child ContextAware Dynamic
        // 3) Plain Dynamic (no ContextAware)
        TestContextAwareConverter ca1 = new TestContextAwareConverter();
        TestCompositeConverter comp = new TestCompositeConverter();
        TestContextAwareConverter caChild = new TestContextAwareConverter();
        TestDynamicConverter plain = new TestDynamicConverter();

        // assemble
        ca1.setNext(comp);
        comp.setNext(plain);
        comp.childConverter = caChild;
        caChild.setNext(null);
        plain.setNext(null);

        ConverterUtil.setContextForConverters(ctx, ca1);

        assertSame(ctx, ca1.getContext());
        assertSame(ctx, caChild.getContext());
        // plain converter is not ContextAware – nothing to assert
    }

    @Test
    public void setContextForConverters_nullHeadDoesNotThrow() {
        SimpleContext ctx = new SimpleContext();
        ConverterUtil.setContextForConverters(ctx, null);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Combined scenario – start + context propagation on a complex tree   */
    /* --------------------------------------------------------------------- */

    @Test
    public void combined_startAndContextPropagation() {
        SimpleContext ctx = new SimpleContext();

        // Composite root
        TestCompositeConverter root = new TestCompositeConverter();

        // Child chain inside composite: ContextAware -> Dynamic
        TestContextAwareConverter innerCA = new TestContextAwareConverter();
        TestDynamicConverter innerDyn = new TestDynamicConverter();
        innerCA.setNext(innerDyn);
        innerDyn.setNext(null);
        root.childConverter = innerCA;   // child of composite

        // Next converter after root (plain dynamic)
        TestDynamicConverter afterRoot = new TestDynamicConverter();
        root.setNext(afterRoot);
        afterRoot.setNext(null);

        // Apply both utilities
        ConverterUtil.setContextForConverters(ctx, root);
        ConverterUtil.startConverters(root);

        // Verify context propagation
        assertSame(ctx, innerCA.getContext());

        // Verify start() calls on all converters
        assertTrue(root.started);
        assertTrue(innerCA.started);
        assertTrue(innerDyn.started);
        assertTrue(afterRoot.started);
    }
}
