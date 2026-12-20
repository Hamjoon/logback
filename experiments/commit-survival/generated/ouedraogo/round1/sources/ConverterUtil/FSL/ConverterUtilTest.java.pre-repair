package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link ConverterUtil}.
 *
 * The tests create small concrete implementations of the abstract
 * {@link Converter}, {@link DynamicConverter} and {@link CompositeConverter}
 * hierarchy.  They also provide a very small {@link Context} implementation
 * that records the context that has been set on {@link ContextAware}
 * converters.
 *
 * All tests use only the public API that is visible in the source file
 * supplied in the prompt and the method signatures of the dependent
 * interfaces.  No external Logback classes are used and nothing is mocked.
 */
public class ConverterUtilTest {

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation used by the tests.
     * ------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** --------------------------------------------------------------------
     *  Simple concrete {@link Converter} that also implements {@link ContextAware}
     * ------------------------------------------------------------------- */
    private static class SimpleConverter extends Converter<String> implements ContextAware {
        private Context context;
        private Converter<String> next;

        @Override public String convert(String event) { return event; }

        @Override public void setNext(Converter<String> next) { this.next = next; }
        @Override public Converter<String> getNext() { return next; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        // The rest of ContextAware methods are no‑ops for the test.
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
    }

    /** --------------------------------------------------------------------
     *  Concrete {@link DynamicConverter} that records whether {@code start()}
     *  has been invoked.
     * ------------------------------------------------------------------- */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        boolean started = false;
        private Converter<String> next;

        @Override public String convert(String event) { return event; }

        @Override public void start() { started = true; }

        @Override public void setNext(Converter<String> next) { this.next = next; }
        @Override public Converter<String> getNext() { return next; }
    }

    /** --------------------------------------------------------------------
     *  Concrete {@link CompositeConverter} that records {@code start()}
     *  and holds a child converter.
     * ------------------------------------------------------------------- */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        boolean started = false;
        private Converter<String> next;
        // expose the protected field so we can initialise it
        TestCompositeConverter(Converter<String> child) {
            this.childConverter = child;
        }

        @Override public String convert(String event) { return event; }

        @Override public void start() { started = true; }

        @Override public void setNext(Converter<String> next) { this.next = next; }
        @Override public Converter<String> getNext() { return next; }
    }

    /** --------------------------------------------------------------------
     *  Test {@link ConverterUtil#startConverters(Converter)}.
     * ------------------------------------------------------------------- */
    @Test
    public void testStartConverters_MixedChain() {
        // Build a chain:  head -> dynamic -> composite -> simple
        TestDynamicConverter dyn = new TestDynamicConverter();
        TestCompositeConverter comp = new TestCompositeConverter(new SimpleConverter());
        SimpleConverter simple = new SimpleConverter();

        dyn.setNext(comp);
        comp.setNext(simple);

        // invoke the utility
        ConverterUtil.startConverters(dyn);

        // verify that start() was called on both dynamic and composite
        assertTrue("DynamicConverter should have been started", dyn.started);
        assertTrue("CompositeConverter should have been started", comp.started);
        // SimpleConverter does not have a start() method – nothing to verify
    }

    /** --------------------------------------------------------------------
     *  Test {@link ConverterUtil#findTail(Converter)}.
     * ------------------------------------------------------------------- */
    @Test
    public void testFindTail_SingleElement() {
        SimpleConverter only = new SimpleConverter();
        Converter<String> tail = ConverterUtil.findTail(only);
        assertSame("Tail of a single‑element chain must be the element itself", only, tail);
    }

    @Test
    public void testFindTail_MultipleElements() {
        SimpleConverter c1 = new SimpleConverter();
        SimpleConverter c2 = new SimpleConverter();
        SimpleConverter c3 = new SimpleConverter();

        c1.setNext(c2);
        c2.setNext(c3);

        Converter<String> tail = ConverterUtil.findTail(c1);
        assertSame("Tail should be the last converter in the chain", c3, tail);
    }

    /** --------------------------------------------------------------------
     *  Test {@link ConverterUtil#setContextForConverters(Context, Converter)}.
     * ------------------------------------------------------------------- */
    @Test
    public void testSetContextForConverters_WithContextAwareConverters() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testCtx");

        // Build a chain:  composite (with child) -> dynamic -> simple
        SimpleConverter child = new SimpleConverter();               // context‑aware
        TestCompositeConverter comp = new TestCompositeConverter(child);
        TestDynamicConverter dyn = new TestDynamicConverter();
        SimpleConverter simple = new SimpleConverter();              // context‑aware

        comp.setNext(dyn);
        dyn.setNext(simple);

        // set the context
        ConverterUtil.setContextForConverters(ctx, comp);

        // verify that every ContextAware converter received the same context
        assertSame("Composite child should have received the context", ctx, child.getContext());
        assertSame("Simple converter at the tail should have received the context", ctx, simple.getContext());

        // converters that are not ContextAware (our TestDynamicConverter) should be ignored
        // – no exception means the method behaved correctly
    }

    /** --------------------------------------------------------------------
     *  Test that {@code setContextForConverters} gracefully handles a null head.
     * ------------------------------------------------------------------- */
    @Test
    public void testSetContextForConverters_NullHead() {
        SimpleContext ctx = new SimpleContext();
        // should not throw any exception
        ConverterUtil.setContextForConverters(ctx, null);
    }

    /** --------------------------------------------------------------------
     *  Test that {@code startConverters} gracefully handles a null head.
     * ------------------------------------------------------------------- */
    @Test
    public void testStartConverters_NullHead() {
        // should not throw any exception
        ConverterUtil.startConverters(null);
    }

    /** --------------------------------------------------------------------
     *  Test that {@code findTail} returns {@code null} for a {@code null} head.
     * ------------------------------------------------------------------- */
    @Test
    public void testFindTail_NullHead() {
        assertNull("Tail of a null head must be null", ConverterUtil.findTail(null));
    }
}
