package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ConverterUtilTest {

    /* --------------------------------------------------------------
     *  Minimal concrete implementations needed for the tests
     * -------------------------------------------------------------- */

    /** A very small {@link Context} implementation that simply records
     *  the last ContextAware that received it. */
    private static class SimpleContext implements Context {

        // only the methods required by the test are meaningfully implemented
        @Override public PropertyContainer getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
    }

    /** Simple concrete {@link DynamicConverter} that records whether
     *  {@code start()} has been invoked. */
    private static class SimpleDynamicConverter extends DynamicConverter<Object> {
        boolean started = false;

        @Override
        public String convert(Object event) { return null; }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return started; }
    }

    /** Simple concrete {@link CompositeConverter} that records whether
     *  {@code start()} has been invoked and forwards the supplied child
     *  converter. */
    private static class SimpleCompositeConverter extends CompositeConverter<Object> {
        boolean started = false;
        Converter<Object> childConverter;

        SimpleCompositeConverter(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        public String convert(Object event) { return null; }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return started; }
    }

    /** Simple {@link Converter} that also implements {@link ContextAware}
     *  to allow us to verify that {@code setContext} is propagated. */
    private static class ContextAwareConverter extends SimpleDynamicConverter implements ContextAware {
        Context receivedContext = null;

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
        }

        @Override
        public Context getContext() {
            return receivedContext;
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

    /* --------------------------------------------------------------
     *  Test cases for ConverterUtil.startConverters
     * -------------------------------------------------------------- */

    @Test
    public void startConverters_invokesStartOnDynamicAndCompositeRecursively() {
        // Build a chain:
        // head -> dyn1 -> comp -> dyn2 -> null
        SimpleDynamicConverter dyn1 = new SimpleDynamicConverter();
        SimpleDynamicConverter dyn2 = new SimpleDynamicConverter();
        SimpleCompositeConverter comp = new SimpleCompositeConverter(dyn2);
        dyn1.setNext(comp);
        // head is dyn1
        ConverterUtil.startConverters(dyn1);

        // Verify that start() was called on each relevant converter
        assertTrue("dyn1 should have been started", dyn1.started);
        assertTrue("Composite should have been started", comp.started);
        assertTrue("dyn2 (child of composite) should have been started", dyn2.started);
    }

    @Test
    public void startConverters_handlesEmptyChainGracefully() {
        // Passing null should simply do nothing and not throw
        ConverterUtil.startConverters(null);
        // No exception -> test passes
    }

    /* --------------------------------------------------------------
     *  Test cases for ConverterUtil.findTail
     * -------------------------------------------------------------- */

    @Test
    public void findTail_returnsLastElementInMultiElementChain() {
        SimpleDynamicConverter first = new SimpleDynamicConverter();
        SimpleDynamicConverter second = new SimpleDynamicConverter();
        SimpleDynamicConverter third = new SimpleDynamicConverter();

        first.setNext(second);
        second.setNext(third);
        // third.getNext() == null

        Converter<Object> tail = ConverterUtil.findTail(first);
        assertSame("Tail should be the third converter", third, tail);
    }

    @Test
    public void findTail_returnsSameInstanceWhenOnlyOneElement() {
        SimpleDynamicConverter single = new SimpleDynamicConverter();
        Converter<Object> tail = ConverterUtil.findTail(single);
        assertSame(single, tail);
    }

    @Test
    public void findTail_returnsNullWhenHeadIsNull() {
        assertNull(ConverterUtil.findTail(null));
    }

    /* --------------------------------------------------------------
     *  Test cases for ConverterUtil.setContextForConverters
     * -------------------------------------------------------------- */

    @Test
    public void setContextForConverters_propagatesContextToAllContextAwareConverters() {
        SimpleContext ctx = new SimpleContext();

        // Build a chain:
        // head (ContextAware) -> comp (ContextAware) -> child (ContextAware) -> null
        ContextAwareConverter head = new ContextAwareConverter();
        ContextAwareConverter child = new ContextAwareConverter();
        SimpleCompositeConverter comp = new SimpleCompositeConverter(child);
        // make the composite itself also context‑aware
        ContextAwareConverter compAware = new ContextAwareConverter();
        compAware.setNext(comp);
        head.setNext(compAware);

        ConverterUtil.setContextForConverters(ctx, head);

        // Verify that each ContextAware converter received the same context
        assertSame("Head should have received the context", ctx, head.getContext());
        assertSame("Composite wrapper should have received the context", ctx, compAware.getContext());
        assertSame("Child inside composite should have received the context", ctx, child.getContext());
    }

    @Test
    public void setContextForConverters_ignoresConvertersThatAreNotContextAware() {
        // Chain: non‑context‑aware dynamic -> context‑aware dynamic
        SimpleDynamicConverter nonAware = new SimpleDynamicConverter();
        ContextAwareConverter aware = new ContextAwareConverter();
        nonAware.setNext(aware);

        SimpleContext ctx = new SimpleContext();
        ConverterUtil.setContextForConverters(ctx, nonAware);

        // nonAware does not implement ContextAware, so nothing to check there.
        // aware should have received the context.
        assertSame(ctx, aware.getContext());
    }

    @Test
    public void setContextForConverters_handlesNullHeadGracefully() {
        // Should simply do nothing and not throw
        ConverterUtil.setContextForConverters(new SimpleContext(), null);
    }
}
