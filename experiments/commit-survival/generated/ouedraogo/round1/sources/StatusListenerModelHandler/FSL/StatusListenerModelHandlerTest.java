package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.Map;
import java.util.Stack;
import java.util.HashMap;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link StatusListenerModelHandler}.
 *
 * The tests use only the public API that is listed in the specification.
 * Simple stub implementations of {@link Context}, {@link StatusManager},
 * and concrete {@link StatusListener} classes are provided inside the test
 * file.  No external mocking frameworks are used.
 */
public class StatusListenerModelHandlerTest {

    /* -------------------------------------------------------------
     *  Minimal stub implementations required by the handler
     * ------------------------------------------------------------- */

    /** Simple {@link Context} implementation that returns a stub {@link StatusManager}. */
    static class StubContext implements Context {
        private final StubStatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Stub {@link StatusManager} that records added listeners and always returns {@code Boolean.TRUE}. */
    static class StubStatusManager extends StatusManager {
        private final java.util.List<StatusListener> listeners = new java.util.ArrayList<>();

        @Override public Boolean add(StatusListener listener) {
            listeners.add(listener);
            return Boolean.TRUE;
        }

        // The remaining abstract methods of StatusManager are given dummy implementations.
        @Override public void add(Status status) { }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public boolean isErrorFree() { return true; }
        @Override public int getCount() { return 0; }
        @Override public int getCount(int level) { return 0; }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(StatusListener listener) { }
    }

    /** A {@link StatusListener} that also implements {@link ContextAware} and {@link LifeCycle}. */
    public static class SimpleListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;
        private final java.util.List<Status> received = new java.util.ArrayList<>();

        @Override public void addStatusEvent(Status status) { received.add(status); }

        // ContextAware
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { }

        // LifeCycle
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** A {@link StatusListener} that implements {@link ContextAware} but **not** {@link LifeCycle}. */
    public static class ContextAwareOnlyListener implements StatusListener, ContextAware {
        private Context context;
        @Override public void addStatusEvent(Status status) { }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { }
    }

    /** Helper model that allows us to set the class name that the handler will read. */
    static class TestStatusListenerModel extends StatusListenerModel {
        private final String className;

        TestStatusListenerModel(String className) {
            this.className = className;
        }

        @Override public String getClassName() {
            return className;
        }
    }

    /** Subclass of the handler that captures warning messages for verification. */
    static class WarnCapturingHandler extends StatusListenerModelHandler {
        String lastWarn = null;

        WarnCapturingHandler(Context context) {
            super(context);
        }

        @Override
        public void addWarn(String msg) {
            this.lastWarn = msg;
            super.addWarn(msg);
        }
    }

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    /** Successful handling – listener is created, added, context set and started. */
    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // make the class name import to itself so that getImport returns the same string
        String fqcn = SimpleListener.class.getName();
        mic.addImport(fqcn, fqcn);

        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);
        TestStatusListenerModel model = new TestStatusListenerModel(fqcn);

        // ----- handle -----
        handler.handle(mic, model);

        // The listener must be on the object stack
        Object top = mic.peekObject();
        assertTrue("Listener should be pushed on the stack", top instanceof SimpleListener);
        SimpleListener listener = (SimpleListener) top;

        // Context must have been injected
        assertSame("Context should be injected into listener", context, listener.getContext());

        // ----- postHandle -----
        handler.postHandle(mic, model);

        // LifeCycle.start() must have been called
        assertTrue("Listener.start() should have been invoked", listener.isStarted());

        // The listener must have been popped from the stack
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    /** Empty class name – handler records an error and does not push anything on the stack. */
    @Test
    public void testHandleEmptyClassName() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);
        TestStatusListenerModel model = new TestStatusListenerModel("");

        handler.handle(mic, model);

        // No object should have been pushed
        assertTrue("Object stack should stay empty when class name is empty", mic.isObjectStackEmpty());

        // postHandle must simply return without exception
        handler.postHandle(mic, model);
        assertTrue("Object stack still empty after postHandle", mic.isObjectStackEmpty());
    }

    /** Class not found – handle should throw ModelHandlerException. */
    @Test(expected = ModelHandlerException.class)
    public void testHandleClassNotFound() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // import a non‑existent class name (no import mapping needed – getImport will return null)
        String bogus = "non.existent.Listener";
        mic.addImport(bogus, bogus);

        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);
        TestStatusListenerModel model = new TestStatusListenerModel(bogus);

        // Expect an exception because the class cannot be loaded
        handler.handle(mic, model);
    }

    /** Listener implements ContextAware but not LifeCycle – start() must not be called. */
    @Test
    public void testPostHandleWithoutLifeCycle() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        String fqcn = ContextAwareOnlyListener.class.getName();
        mic.addImport(fqcn, fqcn);

        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);
        TestStatusListenerModel model = new TestStatusListenerModel(fqcn);

        handler.handle(mic, model);
        Object o = mic.peekObject();
        assertTrue(o instanceof ContextAwareOnlyListener);

        // postHandle – should not attempt to start anything
        handler.postHandle(mic, model);

        // Stack must be cleaned up
        assertTrue(mic.isObjectStackEmpty());
    }

    /** When the object on the stack differs from the listener, a warning is issued. */
    @Test
    public void testPostHandleStackMismatchWarns() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        String fqcn = SimpleListener.class.getName();
        mic.addImport(fqcn, fqcn);

        WarnCapturingHandler handler = new WarnCapturingHandler(context);
        TestStatusListenerModel model = new TestStatusListenerModel(fqcn);

        handler.handle(mic, model);
        // Replace the listener on the stack with a different object
        mic.popObject();                     // remove the real listener
        mic.pushObject(new Object());        // push a dummy object

        handler.postHandle(mic, model);

        assertNotNull("A warning should have been recorded", handler.lastWarn);
        assertTrue("Warning message should mention stack mismatch",
                handler.lastWarn.contains("statusListener"));
    }
}
