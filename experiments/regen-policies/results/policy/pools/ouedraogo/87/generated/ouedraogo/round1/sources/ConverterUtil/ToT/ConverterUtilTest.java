package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterUtilTest {

    /**
     * Minimal concrete {@link Converter} implementation that simply returns a constant string.
     */
    private static class SimpleConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return "simple";
        }
    }

    /**
     * A {@link DynamicConverter} that records whether {@code start()} has been invoked.
     * The class hierarchy in Logback is {@code DynamicConverter<E> extends Converter<E>}.
     * We extend {@code DynamicConverter} directly and provide the required abstract method.
     */
    private static class RecordingDynamicConverter extends DynamicConverter<String> {
        boolean started = false;

        @Override
        public String convert(String event) {
            return "dynamic";
        }

        @Override
        public void start() {
            started = true;
        }
    }

    /**
     * A {@link CompositeConverter} that records {@code start()} calls and holds a child
     * converter.  The child converter is supplied via the constructor.
     */
    private static class RecordingCompositeConverter extends CompositeConverter<String> {
        boolean started = false;
        final Converter<String> childConverter;

        RecordingCompositeConverter(Converter<String> child) {
            this.childConverter = child;
        }

        @Override
        public String convert(String event) {
            return "composite";
        }

        @Override
        public void start() {
            started = true;
        }
    }

    /**
     * A converter that also implements {@link ContextAware}.  It stores the context
     * passed to {@code setContext} so that the test can verify that the context was
     * correctly propagated.
     */
    private static class ContextAwareConverter extends SimpleConverter implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        // The remaining ContextAware methods are irrelevant for this test.
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * A very small {@link Context} implementation that only records the name.
     * All other methods are no‑ops because the tests do not depend on them.
     */
    private static class SimpleContext implements Context {
        private String name;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        // ----- the rest of the Context contract (no‑op implementations) -----
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------------- *
     *  Tests for ConverterUtil.findTail()
     * --------------------------------------------------------------------- */

    @Test
    public void findTailSingleElement() {
        Converter<String> head = new SimpleConverter();
        Converter<String> tail = ConverterUtil.findTail(head);
        assertThat(tail, is(sameInstance(head)));
    }

    @Test
    public void findTailMultipleElements() {
        SimpleConverter c1 = new SimpleConverter();
        SimpleConverter c2 = new SimpleConverter();
        SimpleConverter c3 = new SimpleConverter();

        c1.setNext(c2);
        c2.setNext(c3);
        // c3.next stays null

        Converter<String> tail = ConverterUtil.findTail(c1);
        assertThat(tail, is(sameInstance(c3)));
    }

    @Test
    public void findTailWithNullHead() {
        Converter<String> tail = ConverterUtil.findTail(null);
        assertNull(tail);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for ConverterUtil.setContextForConverters()
     * --------------------------------------------------------------------- */

    @Test
    public void setContextIsPropagatedToAllConvertersIncludingChildren() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("test-context");

        // Build a chain: head → composite → simple
        SimpleConverter leaf = new SimpleConverter();               // not ContextAware
        RecordingCompositeConverter composite = new RecordingCompositeConverter(leaf);
        ContextAwareConverter head = new ContextAwareConverter();

        head.setNext(composite);   // head → composite → leaf

        // invoke the utility method
        ConverterUtil.setContextForConverters(ctx, head);

        // head implements ContextAware – it must have received the context
        assertThat(((ContextAware) head).getContext(), is(sameInstance(ctx)));

        // composite is not ContextAware, but its child (leaf) also is not.
        // The test therefore verifies that no exception is thrown and that the
        // method walks the whole structure.
        // To be extra sure we also check that the child chain was visited:
        // we replace leaf with a ContextAwareConverter and repeat.
        ContextAwareConverter leafAware = new ContextAwareConverter();
        RecordingCompositeConverter composite2 = new RecordingCompositeConverter(leafAware);
        head.setNext(composite2);

        // reset context on leafAware
        leafAware.setContext(null);
        ConverterUtil.setContextForConverters(ctx, head);
        assertThat(leafAware.getContext(), is(sameInstance(ctx)));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for ConverterUtil.startConverters()
     * --------------------------------------------------------------------- */

    @Test
    public void startConvertersInvokesStartOnDynamicAndCompositeConvertersRecursively() {
        // Build the following structure:
        // head (Dynamic) → composite (Composite) → child (Dynamic) → simple
        RecordingDynamicConverter headDyn = new RecordingDynamicConverter();
        RecordingDynamicConverter childDyn = new RecordingDynamicConverter();
        SimpleConverter leaf = new SimpleConverter();

        RecordingCompositeConverter composite = new RecordingCompositeConverter(childDyn);
        // composite’s child is childDyn; childDyn's next will be leaf
        childDyn.setNext(leaf);
        // link the chain: headDyn → composite → (childDyn already linked to leaf)
        headDyn.setNext(composite);

        // Before invoking startConverters, none of the start flags should be true
        assertFalse(headDyn.started);
        assertFalse(composite.started);
        assertFalse(childDyn.started);

        ConverterUtil.startConverters(headDyn);

        // All DynamicConverters (headDyn and childDyn) must have been started
        assertTrue(headDyn.started);
        assertTrue(childDyn.started);
        // The CompositeConverter must also have been started
        assertTrue(composite.started);
    }

    @Test
    public void startConvertersSkipsNonDynamicNonCompositeConverters() {
        SimpleConverter simple = new SimpleConverter(); // does not implement Dynamic or Composite
        // chain of a single simple converter
        ConverterUtil.startConverters(simple);
        // No exception – test passes if method simply iterates without NPE
    }

    @Test
    public void startConvertersHandlesNullHeadGracefully() {
        // Should not throw any exception
        ConverterUtil.startConverters(null);
    }
}
