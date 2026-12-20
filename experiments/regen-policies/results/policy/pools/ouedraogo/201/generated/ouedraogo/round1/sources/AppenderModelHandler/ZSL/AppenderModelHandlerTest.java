package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link AppenderModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Skipping processing when the appender is not referenced.</li>
 *   <li>Handling of instantiation errors.</li>
 *   <li>Successful handling and post‑handling of a real appender.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects (or tiny test‑specific
 * subclasses) that are built from the public API that appears in the supplied
 * signatures.
 */
public class AppenderModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods return harmless defaults; the handler never uses any
     * advanced functionality of {@link Context}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
        // default methods from the interface are inherited automatically
    }

    /**
     * A thin concrete subclass of {@link ModelInterpretationContext} that lets the
     * test control the behaviour of {@code hasDependers} and {@code subst}.
     */
    private static class TestMIC extends ModelInterpretationContext {

        private boolean hasDependersResult = true;
        private final Set<String> pushedAppenders = new HashSet<>();

        TestMIC(Context ctx) {
            super(ctx);
        }

        /** Allows the test to decide whether a dependee is considered referenced. */
        void setHasDependersResult(boolean result) {
            this.hasDependersResult = result;
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            return hasDependersResult;
        }

        @Override
        public String subst(String ref) {
            // In these tests we do not need any variable substitution.
            return ref;
        }

        @Override
        public void markStartOfNamedDependee(String name) {
            // remember that the name was marked – useful for assertions if needed
            pushedAppenders.add(name);
        }

        /** Helper to query whether a name was marked as started. */
        boolean isDependeeMarked(String name) {
            return pushedAppenders.contains(name);
        }
    }

    /**
     * Helper that creates an {@link AppenderModel} and sets its {@code name}
     * and {@code className} via reflection. The real Logback model classes expose
     * setters, but they are not part of the supplied signatures, so reflection
     * is used to keep the test independent of those hidden members.
     */
    private static AppenderModel createAppenderModel(String name, String className) throws Exception {
        AppenderModel model = new AppenderModel();

        // The fields are defined in the superclass {@code NamedComponentModel}
        // – they are called "name" and "className".  Use reflection to set them.
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);

        Field classField = NamedComponentModel.class.getDeclaredField("className");
        classField.setAccessible(true);
        classField.set(model, className);

        return model;
    }

    /** Utility to read private boolean fields of {@link AppenderModelHandler}. */
    private static boolean getPrivateBoolean(AppenderModelHandler<?> handler, String fieldName) throws Exception {
        Field f = AppenderModelHandler.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /** Utility to read the private {@code appender} field. */
    @SuppressWarnings("unchecked")
    private static <E> Appender<E> getAppender(AppenderModelHandler<E> handler) throws Exception {
        Field f = AppenderModelHandler.class.getDeclaredField("appender");
        f.setAccessible(true);
        return (Appender<E>) f.get(handler);
    }

    @Test
    public void testHandleSkipsWhenNoDepender() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMIC mic = new TestMIC(context);
        mic.setHasDependersResult(false); // simulate “not referenced”

        // The class name does not matter because processing will be skipped.
        AppenderModel model = createAppenderModel("SKIPME", "ch.qos.logback.core.ConsoleAppender");

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(context);
        handler.handle(mic, model);

        // The handler should have set its internal “skipped” flag.
        assertTrue(getPrivateBoolean(handler, "skipped"));
        // The model must be marked as skipped.
        assertTrue(model.isSkipped());

        // No appender should have been created.
        assertNull(getAppender(handler));
    }

    @Test
    public void testHandleInstantiationError() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMIC mic = new TestMIC(context);
        mic.setHasDependersResult(true); // the appender is referenced

        // Use a bogus class name so that OptionHelper.instantiateByClassName fails.
        AppenderModel model = createAppenderModel("BAD", "non.existent.FakeAppender");

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(context);
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to class‑loading failure");
        } catch (ModelHandlerException e) {
            // Expected path – the exception wraps the original class‑loading error.
        }

        // The handler must have recorded the error state.
        assertTrue(getPrivateBoolean(handler, "inError"));
        // The model should NOT be marked as skipped (it was processed but failed).
        assertFalse(model.isSkipped());
        // No appender instance should be stored.
        assertNull(getAppender(handler));
    }

    @Test
    public void testSuccessfulHandleAndPostHandle() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMIC mic = new TestMIC(context);
        mic.setHasDependersResult(true);

        // Use Logback's ConsoleAppender – it is a concrete Appender implementation.
        String consoleAppenderClass = "ch.qos.logback.core.ConsoleAppender";

        AppenderModel model = createAppenderModel("CONSOLE", consoleAppenderClass);

        // Prepare the object map that the handler expects to find.
        Map<String, Object> objectMap = mic.getObjectMap();
        @SuppressWarnings("unchecked")
        Map<String, Appender<String>> appenderBag = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(context);
        handler.handle(mic, model);

        // After successful handle, internal flags must be false.
        assertFalse(getPrivateBoolean(handler, "inError"));
        assertFalse(getPrivateBoolean(handler, "skipped"));

        // The appender must have been instantiated and pushed onto the MIC stack.
        Appender<String> createdAppender = getAppender(handler);
        assertNotNull(createdAppender);
        assertEquals("CONSOLE", createdAppender.getName());

        // The object stack now contains the appender; postHandle will pop it.
        assertSame(createdAppender, mic.peekObject());

        // Invoke postHandle – this should start the appender (LifeCycle) and
        // register it in the appender bag.
        handler.postHandle(mic, model);

        // Verify that the appender was started.
        assertTrue(((LifeCycle) createdAppender).isStarted());

        // Verify that the appender bag contains the newly created appender.
        assertSame(createdAppender, appenderBag.get("CONSOLE"));

        // The stack should be clean after postHandle.
        assertTrue(mic.isObjectStackEmpty());

        // Verify that the MIC recorded the start of the named dependee.
        assertTrue(mic.isDependeeMarked("CONSOLE"));
    }
}
