package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConverterUtil}.  The tests create tiny concrete
 * implementations of the library abstract classes (Converter, DynamicConverter,
 * CompositeConverter) and a minimal {@link Context} implementation.  No external
 * libraries or mocking frameworks are used – the objects are real instances
 * built only with constructors and methods that are part of the public API
 * shown in the task description.
 */
public class ConverterUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Minimal Context implementation – only the methods required for the   */
    /*  test are functional; the rest return harmless defaults.              */
    /* --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private ContextAware lastAware;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /* --------------------------------------------------------------------- */
    /*  Simple Converter that also implements ContextAware so we can verify */
    /*  that setContextForConverters really sets the context.                */
    /* --------------------------------------------------------------------- */
    private static class SimpleContextAwareConverter extends Converter<String>
            implements ContextAware {

        private Context context;
        private boolean started = false;

        @Override public String convert(String event) { return null; }

        // ----- ContextAware -------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }

        // ----- life‑cycle hook used by startConverters --------------------
        public void start() { this.started = true; }
        public boolean isStarted() { return started; }
    }

    /* --------------------------------------------------------------------- */
    /*  DynamicConverter concrete subclass – only start() is needed.         */
    /* --------------------------------------------------------------------- */
    private static class SimpleDynamicConverter extends DynamicConverter<String> {
        private boolean started = false;

        @Override public String convert(String event) { return null; }
        public void start() { this.started = true; }
        public boolean isStarted() { return started; }
    }

    /* --------------------------------------------------------------------- */
    /*  CompositeConverter concrete subclass – holds a child converter.      */
    /* --------------------------------------------------------------------- */
    private static class SimpleCompositeConverter extends CompositeConverter<String> {
        // childConverter field is package‑private in the real library; we can set it
        // directly because the test class lives in the same package.
        SimpleCompositeConverter(Converter<String> child) {
            this.childConverter = child;
        }

        @Override public String convert(String event) { return null; }
        public void start() { started = true; }
        private boolean started = false;
        public boolean isStarted() { return started; }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for findTail()                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindTailSingleElement() {
        SimpleContextAwareConverter head = new SimpleContextAwareConverter();
        Converter<String> tail = ConverterUtil.findTail(head);
        assertSame("Tail of a single‑element chain must be the head itself", head, tail);
    }

    @Test
    public void testFindTailMultipleElements() {
        SimpleContextAwareConverter c1 = new SimpleContextAwareConverter();
        SimpleContextAwareConverter c2 = new SimpleContextAwareConverter();
        SimpleContextAwareConverter c3 = new SimpleContextAwareConverter();

        c1.setNext(c2);
        c2.setNext(c3);

        Converter<String> tail = ConverterUtil.findTail(c1);
        assertSame("Tail must be the last element in the chain", c3, tail);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for startConverters()                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartConvertersWithOnlyDynamicConverters() {
        SimpleDynamicConverter d1 = new SimpleDynamicConverter();
        SimpleDynamicConverter d2 = new SimpleDynamicConverter();

        d1.setNext(d2);               // chain: d1 -> d2
        ConverterUtil.startConverters(d1);

        assertTrue("First dynamic converter must be started", d1.isStarted());
        assertTrue("Second dynamic converter must be started", d2.isStarted());
    }

    @Test
    public void testStartConvertersWithCompositeAndChildren() {
        // child of the composite
        SimpleDynamicConverter child = new SimpleDynamicConverter();

        // composite that owns the child
        SimpleCompositeConverter composite = new SimpleCompositeConverter(child);

        // a dynamic converter that follows the composite in the chain
        SimpleDynamicConverter after = new SimpleDynamicConverter();

        // link the chain: composite -> after
        composite.setNext(after);

        ConverterUtil.startConverters(composite);

        // verify recursive start on child
        assertTrue("Child dynamic converter must be started", child.isStarted());

        // verify start on the composite itself
        assertTrue("Composite converter must be started", composite.isStarted());

        // verify that the next element in the chain is also started
        assertTrue("Converter after the composite must be started", after.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for setContextForConverters()                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetContextForSimpleChain() {
        SimpleContext context = new SimpleContext();

        SimpleContextAwareConverter c1 = new SimpleContextAwareConverter();
        SimpleContextAwareConverter c2 = new SimpleContextAwareConverter();

        c1.setNext(c2);
        ConverterUtil.setContextForConverters(context, c1);

        assertSame("Context must be set on the first converter", context, c1.getContext());
        assertSame("Context must be set on the second converter", context, c2.getContext());
    }

    @Test
    public void testSetContextForCompositeWithChild() {
        SimpleContext context = new SimpleContext();

        // child that is also ContextAware
        SimpleContextAwareConverter child = new SimpleContextAwareConverter();

        // composite that contains the child
        SimpleCompositeConverter composite = new SimpleCompositeConverter(child);

        // top‑level converter that is ContextAware
        SimpleContextAwareConverter top = new SimpleContextAwareConverter();

        // chain: top -> composite
        top.setNext(composite);

        ConverterUtil.setContextForConverters(context, top);

        // top level
        assertSame("Context must be set on the top converter", context, top.getContext());
        // composite itself is not ContextAware, but its child is
        assertSame("Context must be set on the composite's child", context, child.getContext());
    }
}
