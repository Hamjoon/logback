package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.FilterReply;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 tests for {@link AppenderModelHandler}.
 *
 * The tests avoid any external mocking frameworks – all required collaborators
 * are implemented as tiny concrete stubs inside the test class.
 */
public class AppenderModelHandlerTest {

    /* --------------------------------------------------------------------- *
     *  Minimal stub implementations needed for the tests                  *
     * --------------------------------------------------------------------- */

    /** Very small {@link Context} implementation – only the methods used by the
     *  code under test are provided. */
    static class DummyContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configLock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator generator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple {@link Appender} that also implements {@link LifeCycle}.  The
     *  implementation records the {@code started} flag so that the test can
     *  verify that {@code start()} was invoked by {@link AppenderModelHandler}. */
    public static class SimpleAppender extends ContextAwareBase implements Appender<Object> {

        private String name;
        private boolean started = false;
        private Context context;

        @Override public void doAppend(Object event) throws LogbackException { /* no‑op */ }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }

        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        /* The {@link FilterAttachable} methods are not used by the handler – stub them. */
        @Override public void addFilter(ch.qos.logback.core.spi.FilterAttachable.FilterReply filter) { }
        @Override public void clearAllFilters() { }
        @Override public List<ch.qos.logback.core.spi.FilterAttachable.FilterReply> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
    }

    /** A {@link ModelInterpretationContext} that lets the test decide whether
     *  {@code hasDependers(..)} returns {@code true} or {@code false}. */
    static class TestMic extends ModelInterpretationContext {
        private final boolean dependersPresent;

        TestMic(Context ctx, boolean dependersPresent) {
            super(ctx);
            this.dependersPresent = dependersPresent;
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            return dependersPresent;
        }
    }

    /** Helper that builds an {@link AppenderModel} with the required attributes.
     *  The real Logback class provides setters for {@code name} and {@code className};
     *  they are used here via reflection to keep the test independent from the
     *  exact signature of the upstream library. */
    private static AppenderModel buildAppenderModel(String name, String className) throws Exception {
        AppenderModel am = new AppenderModel();

        // The real class has setName / setClassName – try the public methods first.
        // If they are not present (because the stripped API omitted them) fall back
        // to reflection on the private fields.
        try {
            am.getClass().getMethod("setName", String.class).invoke(am, name);
            am.getClass().getMethod("setClassName", String.class).invoke(am, className);
        } catch (NoSuchMethodException e) {
            // Fallback – set the fields directly
            java.lang.reflect.Field fName = am.getClass().getDeclaredField("name");
            java.lang.reflect.Field fClass = am.getClass().getDeclaredField("className");
            fName.setAccessible(true);
            fClass.setAccessible(true);
            fName.set(am, name);
            fClass.set(am, className);
        }
        return am;
    }

    /* --------------------------------------------------------------------- *
     *  Test cases                                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void testHandleSuccessfulInstantiation() throws Exception {
        DummyContext ctx = new DummyContext();
        TestMic mic = new TestMic(ctx, true);
        mic.createAppenderBags();                     // creates the APPENDER_BAG map

        // Prepare the model – we use a symbolic class name that we later map
        // to our concrete SimpleAppender via the import mechanism.
        String symbolicClass = "mySimpleAppender";
        AppenderModel model = buildAppenderModel("myAppender", symbolicClass);
        mic.addImport(symbolicClass, SimpleAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);

        // After a successful handle the appender must be on top of the stack
        Object top = mic.peekObject();
        assertTrue("Appender should be pushed on the object stack", top instanceof SimpleAppender);
        SimpleAppender app = (SimpleAppender) top;
        assertEquals("Appender name must be set by the handler", "myAppender", app.getName());
        assertSame("Appender must have received the same Context", ctx, app.getContext());
    }

    @Test
    public void testHandleSkippedWhenNoDepender() throws Exception {
        DummyContext ctx = new DummyContext();
        // The Mic reports that there is *no* dependant for the given name.
        TestMic mic = new TestMic(ctx, false);
        mic.createAppenderBags();

        AppenderModel model = buildAppenderModel("unused", "anyClass");
        // No import needed – we never reach the instantiation path.

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);

        // Because the handler skipped processing, nothing should be on the stack.
        assertTrue("Object stack must be empty after skipping", mic.isObjectStackEmpty());

        // The model should be marked as skipped – the method lives in Model,
        // we can verify via reflection.
        java.lang.reflect.Method isSkipped = Model.class.getMethod("isSkipped");
        assertTrue("Model must be marked as skipped", (Boolean) isSkipped.invoke(model));
    }

    @Test
    public void testHandleInstantiationFailureThrowsModelHandlerException() throws Exception {
        DummyContext ctx = new DummyContext();
        TestMic mic = new TestMic(ctx, true);
        mic.createAppenderBags();

        // Provide a class name that does NOT exist – OptionHelper will throw.
        String bogusClass = "non.existent.ClassXYZ";
        AppenderModel model = buildAppenderModel("badAppender", bogusClass);
        mic.addImport(bogusClass, bogusClass); // import maps to the same bogus name

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because the class cannot be instantiated");
        } catch (ModelHandlerException e) {
            // Expected path – the cause should be a ClassNotFoundException or one of
            // the OptionHelper specific exceptions.
            assertNotNull("Cause must be present", e.getCause());
        }

        // After a failure the handler marks itself as 'inError', therefore the
        // object stack must stay empty.
        assertTrue("Object stack must be empty after error", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleAddsAppenderToBagAndStartsIt() throws Exception {
        DummyContext ctx = new DummyContext();
        TestMic mic = new TestMic(ctx, true);
        mic.createAppenderBags();

        // Build a model that resolves to SimpleAppender.
        String symbolic = "simpleApp";
        AppenderModel model = buildAppenderModel("appForPost", symbolic);
        mic.addImport(symbolic, SimpleAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);               // push appender onto stack
        handler.postHandle(mic, model);           // invoke post‑handle

        // Verify that the appender was started.
        SimpleAppender app = (SimpleAppender) mic.peekObject(); // after pop, stack is empty, so peek returns null
        // Retrieve the bag from the mic's object map.
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag must exist", bag);
        Appender<Object> stored = bag.get("appForPost");
        assertNotNull("Appender must have been stored in the bag", stored);
        assertTrue("Stored appender must be a SimpleAppender", stored instanceof SimpleAppender);
        assertTrue("Appender must have been started by postHandle", ((SimpleAppender) stored).isStarted());
    }

    @Test
    public void testPostHandleDoesNothingWhenHandlerIsInErrorOrSkipped() throws Exception {
        DummyContext ctx = new DummyContext();

        // 1️⃣   Scenario – handler is in error because instantiation fails.
        TestMic micError = new TestMic(ctx, true);
        micError.createAppenderBags();
        AppenderModel badModel = buildAppenderModel("badOne", "non.existent.Class");
        micError.addImport("non.existent.Class", "non.existent.Class");

        AppenderModelHandler<Object> handlerError = new AppenderModelHandler<>(ctx);
        try {
            handlerError.handle(micError, badModel);
            fail("Expected exception");
        } catch (ModelHandlerException ignored) { }

        // postHandle must return silently – no exception should be thrown.
        handlerError.postHandle(micError, badModel);
        // The object stack must stay empty.
        assertTrue(micError.isObjectStackEmpty());

        // 2️⃣   Scenario – handler was skipped because there are no dependers.
        TestMic micSkipped = new TestMic(ctx, false);
        micSkipped.createAppenderBags();
        AppenderModel skippedModel = buildAppenderModel("skipped", "any.Class");
        AppenderModelHandler<Object> handlerSkipped = new AppenderModelHandler<>(ctx);
        handlerSkipped.handle(micSkipped, skippedModel);
        // now invoke postHandle – it must be a no‑op.
        handlerSkipped.postHandle(micSkipped, skippedModel);
        assertTrue(micSkipped.isObjectStackEmpty());
    }

    @Test
    public void testStaticMakeInstanceCreatesCorrectHandler() {
        DummyContext ctx = new DummyContext();
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(ctx, null);
        assertNotNull("makeInstance must return a non‑null handler", handler);
        assertTrue("Returned handler must be an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);
    }
}
