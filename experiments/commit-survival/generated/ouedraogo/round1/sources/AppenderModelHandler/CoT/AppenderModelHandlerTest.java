package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderModelHandler}.
 *
 * The tests use simple concrete test doubles for the Logback interfaces
 * (Context, Appender, ModelInterpretationContext, AppenderModel) that are
 * sufficient for exercising the logic in {@code handle()} and {@code postHandle()}.
 *
 * No external mocking framework is used – only real objects created with the
 * constructors that appear in the supplied API.
 */
public class AppenderModelHandlerTest {

    /* --------------------------------------------------------------
     *  Test doubles
     * -------------------------------------------------------------- */

    /** Minimal {@link Context} implementation required for the tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link Appender} implementation that records its name and start state. */
    public static class SimpleAppender implements Appender<Object>, LifeCycle {
        private String name;
        private Context context;
        private boolean started = false;

        public SimpleAppender() { }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }

        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { this.started = true; }
        @Override public void stop() { this.started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public void doAppend(Object event) throws LogbackException { /* no‑op */ }
    }

    /** Test double for {@link AppenderModel} that allows us to specify name and class name. */
    private static class TestAppenderModel extends AppenderModel {
        private final String name;
        private final String className;

        TestAppenderModel(String name, String className) {
            this.name = name;
            this.className = className;
        }

        @Override public String getName() { return name; }
        @Override public String getClassName() { return className; }
    }

    /**
     * Minimal {@link ModelInterpretationContext} that lets the test control
     * the behaviour of the methods used by {@code AppenderModelHandler}.
     */
    private static class TestMIC extends ModelInterpretationContext {
        private final boolean hasDependers;
        private final String importedClassName;
        private final Stack<Object> objectStack = new Stack<>();
        private final Map<String, Object> objectMap = new HashMap<>();

        TestMIC(Context context, boolean hasDependers, String importedClassName) {
            super(context);
            this.hasDependers = hasDependers;
            this.importedClassName = importedClassName;
            // initialise the APPENDER_BAG expected by postHandle()
            objectMap.put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());
        }

        @Override public String subst(String ref) { return ref; } // no variable substitution
        @Override public boolean hasDependers(String dependeeName) { return hasDependers; }
        @Override public String getImport(String stem) { return importedClassName; }

        @Override public void pushObject(Object o) { objectStack.push(o); }
        @Override public Object peekObject() { return objectStack.isEmpty() ? null : objectStack.peek(); }
        @Override public Object popObject() { return objectStack.isEmpty() ? null : objectStack.pop(); }

        @Override public Map<String, Object> getObjectMap() { return objectMap; }

        // The remaining methods are not needed for the current test suite.
        @Override public void markStartOfNamedDependee(String name) {}
    }

    /* --------------------------------------------------------------
     *  Tests for public API
     * -------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsAppenderModelHandler() {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new TestMIC(ctx, true, SimpleAppender.class.getName());

        ModelHandlerBase handler = AppenderModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof AppenderModelHandler);
    }

    @Test
    public void testHandleCreatesAppenderWhenDependerExists() throws Exception {
        Context ctx = new TestContext();
        TestMIC mic = new TestMIC(ctx, true, SimpleAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        TestAppenderModel model = new TestAppenderModel("myAppender", SimpleAppender.class.getName());

        handler.handle(mic, model);

        // The appender should have been pushed onto the MIC object stack.
        Object top = mic.peekObject();
        assertNotNull("Appender should be on the object stack", top);
        assertTrue(top instanceof SimpleAppender);
        SimpleAppender app = (SimpleAppender) top;
        assertEquals("myAppender", app.getName());
        assertSame(ctx, app.getContext());
    }

    @Test
    public void testPostHandleRegistersAppenderAndStartsIfLifeCycle() throws Exception {
        Context ctx = new TestContext();
        TestMIC mic = new TestMIC(ctx, true, SimpleAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        TestAppenderModel model = new TestAppenderModel("myAppender", SimpleAppender.class.getName());

        // First invoke handle() to push the appender onto the stack.
        handler.handle(mic, model);
        // Now invoke postHandle() which should start the appender and put it into the APPENDER_BAG.
        handler.postHandle(mic, model);

        // Verify that the appender has been started.
        SimpleAppender app = (SimpleAppender) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG)
                .get("myAppender");
        assertNotNull("Appender should be stored in APPENDER_BAG", app);
        assertTrue("Appender should have been started", app.isStarted());

        // The object stack should be empty after successful postHandle().
        assertTrue("Object stack should be empty after postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleSkipsWhenNoDepender() throws Exception {
        Context ctx = new TestContext();
        TestMIC mic = new TestMIC(ctx, false, SimpleAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        TestAppenderModel model = new TestAppenderModel("unusedAppender", SimpleAppender.class.getName());

        handler.handle(mic, model);

        // Because there is no dependant, the handler should have set 'skipped' and not push anything.
        assertTrue("Object stack must stay empty when skipped", mic.isObjectStackEmpty());

        // postHandle must be a no‑op in this situation.
        handler.postHandle(mic, model);
        // No exception means the test passes.
    }

    @Test
    public void testHandleSetsInErrorWhenInstantiationFails() {
        Context ctx = new TestContext();
        // Provide a class name that does not exist to force OptionHelper to throw.
        TestMIC mic = new TestMIC(ctx, true, "non.existent.FakeAppender");

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        TestAppenderModel model = new TestAppenderModel("badAppender", "non.existent.FakeAppender");

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to class not found");
        } catch (ModelHandlerException e) {
            // Expected path – the handler should have set inError = true.
        }

        // postHandle must not attempt to start or register anything.
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle should be a no‑op when inError is true, but threw: " + e);
        }

        // Ensure that the APPENDER_BAG is still empty.
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> bag = (Map<String, Appender<?>>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must remain empty after error", bag.isEmpty());
    }
}
