package ch.qos.logback.core.model.processor;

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
 * Unit tests for {@link AppenderModelHandler}.
 *
 * The tests create real {@link Context} and {@link ModelInterpretationContext}
 * implementations (minimal stubs) so that no mocking framework is required.
 * They cover the normal flow, the “no dependant” path, and the error path
 * when the appender class cannot be instantiated.
 */
public class AppenderModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /*  Minimal stub implementations required for the tests                */
    /* --------------------------------------------------------------------- */

    /** Very small {@link Context} implementation – only the methods used
     *  by {@link AppenderModelHandler} are given real behaviour; everything
     *  else returns harmless defaults. */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Test‑specific {@link ModelInterpretationContext} that lets us
     *  control the outcome of {@code hasDependers(String)} and the import
     *  resolution used by {@code AppenderModelHandler}. */
    static class TestModelInterpretationContext extends ModelInterpretationContext {

        private final Set<String> knownDependers = new HashSet<>();
        private final Map<String, String> importMap = new HashMap<>();

        public TestModelInterpretationContext(Context context) {
            super(context);
        }

        /** Declare that a given name has a dependant – the handler will
         *  therefore process the appender. */
        void addDepender(String name) {
            knownDependers.add(name);
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            return knownDependers.contains(dependeeName);
        }

        @Override
        public String getImport(String stem) {
            // Return the fully qualified class name if an import was registered,
            // otherwise return the stem unchanged (the typical behaviour of the real MIC).
            return importMap.getOrDefault(stem, stem);
        }

        /** Helper to register an import mapping (stem → fully qualified name). */
        void addImport(String stem, String fqcn) {
            importMap.put(stem, fqcn);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods to build the model objects used by the tests          */
    /* --------------------------------------------------------------------- */

    /** Creates an {@link AppenderModel} with the supplied name and class name.
     *  The real {@code AppenderModel} inherits the setters from its super‑class
     *  {@code NamedComponentModel}; they are part of the public API even if
     *  they are not listed in the excerpt. */
    private static AppenderModel buildAppenderModel(String name, String className) {
        AppenderModel am = new AppenderModel();
        // The following methods exist in the real Logback source.
        am.setName(name);
        am.setClassName(className);
        return am;
    }

    /* --------------------------------------------------------------------- */
    /*  1. Public methods of AppenderModelHandler (extracted)                */
    /* --------------------------------------------------------------------- */

    // Constructor
    // public AppenderModelHandler(Context context)

    // Static factory
    // public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic)

    // Core handling methods
    // public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    // public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException

    /* --------------------------------------------------------------------- */
    /*  2. Basic happy‑path tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleCreatesAppenderAndPushesIt() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        String appenderName = "myAppender";
        String appenderClass = "ch.qos.logback.core.NOPAppender"; // a concrete Appender in Logback core
        mic.addDepender(appenderName);
        mic.addImport(appenderClass, appenderClass); // no transformation needed

        AppenderModel model = buildAppenderModel(appenderName, appenderClass);
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act
        handler.handle(mic, model);

        // Assert – the appender should now be on the MIC object stack
        Object top = mic.peekObject();
        assertNotNull("Appender should have been pushed onto the object stack", top);
        assertTrue("Pushed object must be an Appender", top instanceof Appender);
        assertEquals("Appender name must match the model name", appenderName,
                ((Appender<?>) top).getName());
    }

    @Test
    public void testPostHandleAddsAppenderToBag() throws Exception {
        // Arrange – same set‑up as the previous test
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        String appenderName = "myAppender";
        String appenderClass = "ch.qos.logback.core.NOPAppender";
        mic.addDepender(appenderName);
        mic.addImport(appenderClass, appenderClass);
        mic.createAppenderBags(); // creates the APPENDER_BAG map inside the MIC

        AppenderModel model = buildAppenderModel(appenderName, appenderClass);
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model); // pushes the appender

        // Act
        handler.postHandle(mic, model);

        // Assert – the APPENDER_BAG must contain the newly created appender
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag should exist after createAppenderBags()", bag);
        assertTrue("Appender bag must contain the appender name", bag.containsKey(appenderName));
        assertSame("The appender stored in the bag must be the same instance that was created",
                mic.peekObject(), bag.get(appenderName));
    }

    /* --------------------------------------------------------------------- */
    /*  3. Edge‑case / exceptional scenario tests                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleSkipsWhenNoDepender() throws Exception {
        // Arrange – do NOT register a dependant for the given name
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        String appenderName = "orphanAppender";
        String appenderClass = "ch.qos.logback.core.NOPAppender";
        mic.addImport(appenderClass, appenderClass);

        AppenderModel model = buildAppenderModel(appenderName, appenderClass);
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act
        handler.handle(mic, model);

        // Assert – model must be marked as skipped and nothing should be on the stack
        assertTrue("Model should be marked as skipped", model.isSkipped());
        assertTrue("Object stack must be empty after skipping", mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleThrowsExceptionOnInvalidClass() throws Exception {
        // Arrange – a class name that does not exist
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        String appenderName = "badAppender";
        String bogusClass = "non.existent.FooBarAppender";
        mic.addDepender(appenderName);
        mic.addImport(bogusClass, bogusClass);

        AppenderModel model = buildAppenderModel(appenderName, bogusClass);
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act – should throw ModelHandlerException wrapped around the ClassNotFoundException
        handler.handle(mic, model);
    }

    @Test
    public void testPostHandleNoOpWhenSkipped() throws Exception {
        // Arrange – force the handler into the “skipped” state
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        String appenderName = "skippedAppender";
        String appenderClass = "ch.qos.logback.core.NOPAppender";
        // No dependant -> handle will mark the model as skipped
        mic.addImport(appenderClass, appenderClass);
        AppenderModel model = buildAppenderModel(appenderName, appenderClass);
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model); // will set skipped = true

        // Act – postHandle should simply return without throwing
        handler.postHandle(mic, model);

        // Assert – nothing should have been added to the APPENDER_BAG
        mic.createAppenderBags(); // ensure the bag exists for the check
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must be empty because postHandle was a no‑op", bag.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  4. Static factory method test                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceFactoryReturnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory must return a non‑null handler", handler);
        assertTrue("Factory must return an instance of AppenderModelHandler",
                handler instanceof AppenderModelHandler);
    }
}
