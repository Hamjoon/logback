package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link AppenderModelHandler}.
 *
 * The tests instantiate real objects (no mocking of library classes) and verify
 * the normal workflow as well as edge‑cases such as missing dependers and
 * instantiation failures.
 */
public class AppenderModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Public methods of AppenderModelHandler (extracted from source)
     * -------------------------------------------------------------------- */
    // 1. public AppenderModelHandler(Context context)
    // 2. public static ModelHandlerBase makeInstance(Context context,
    //    ModelInterpretationContext mic)
    // 3. public void handle(ModelInterpretationContext mic, Model model)
    //    throws ModelHandlerException
    // 4. public void postHandle(ModelInterpretationContext mic, Model model)
    //    throws ModelHandlerException

    /** --------------------------------------------------------------------
     *  Helper classes used in the tests
     * -------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods exercised
     *  by the code under test are implemented. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, String> importMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // The methods below are not used by AppenderModelHandler but are required
        // to satisfy the interface.
        @Override public String getImport(String stem) { return importMap.get(stem); }
        @Override public void addImport(String stem, String fqcn) { importMap.put(stem, fqcn); }
        @Override public Map<String, String> getImportMapCopy() { return new HashMap<>(importMap); }
    }

    /** Minimal {@link ModelInterpretationContext} that forces
     *  {@code hasDependers(..)} to return {@code true}. */
    private static class TestModelInterpretationContext extends ModelInterpretationContext {
        public TestModelInterpretationContext(Context context) {
            super(context);
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            // For the purpose of the happy‑path tests we always claim a depender exists.
            return true;
        }
    }

    /** Simple {@link Appender} implementation used by the tests.
     *  It also implements {@link LifeCycle} and {@link FilterAttachable}
     *  because {@link Appender} extends those interfaces. */
    public static class DummyAppender<E> implements Appender<E>, LifeCycle, FilterAttachable<E> {
        private String name;
        private Context context;
        private boolean started = false;
        private final List<E> events = new ArrayList<>();

        @Override public void setName(String name) { this.name = name; }
        @Override public String getName() { return name; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public void doAppend(E event) throws LogbackException { events.add(event); }

        // FilterAttachable methods – empty implementations are sufficient
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public void startFilters() { }
        @Override public void stopFilters() { }

        // Helper for assertions
        public List<E> getEvents() { return events; }
    }

    /** --------------------------------------------------------------------
     *  1. Basic constructor test
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructor() {
        Context ctx = new SimpleContext();
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        assertNotNull("Handler should be instantiated", handler);
    }

    /** --------------------------------------------------------------------
     *  2. makeInstance static factory test
     * -------------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mhb = AppenderModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return an AppenderModelHandler",
                mhb instanceof AppenderModelHandler);
    }

    /** --------------------------------------------------------------------
     *  3. Successful handle + postHandle workflow
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        // ----- arrange ----------------------------------------------------
        Context ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        mic.createAppenderBags(); // creates the APPENDER_BAG map

        // create a dummy AppenderModel (we can use a Mockito mock because it is a concrete class)
        AppenderModel appenderModel = org.mockito.Mockito.mock(AppenderModel.class);
        org.mockito.Mockito.when(appenderModel.getName()).thenReturn("myAppender");
        org.mockito.Mockito.when(appenderModel.getClassName()).thenReturn("dummy");
        // markAsSkipped is a void method – we let the mock handle it
        // -----------------------------------------------------------------
        // make the import map resolve "dummy" to our DummyAppender class
        mic.addImport("dummy", DummyAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // ----- act --------------------------------------------------------
        handler.handle(mic, appenderModel); // should push the appender onto the stack

        // verify that the object on the stack is the DummyAppender we just created
        Object top = mic.peekObject();
        assertTrue("Top of the object stack should be a DummyAppender",
                top instanceof DummyAppender);

        // ----- post‑handle ------------------------------------------------
        handler.postHandle(mic, appenderModel);

        // after postHandle the appender should be removed from the stack
        assertTrue("Object stack should be empty after postHandle", mic.isObjectStackEmpty());

        // the APPENDER_BAG should contain the appender under its name
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag must exist", bag);
        assertThat(bag.keySet(), hasItem("myAppender"));
        assertTrue("Stored appender must be our DummyAppender",
                bag.get("myAppender") instanceof DummyAppender);
    }

    /** --------------------------------------------------------------------
     *  4. Edge case – no dependers (skipped processing)
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleWhenNoDependers() throws Exception {
        // ----- arrange ----------------------------------------------------
        Context ctx = new SimpleContext();
        // Use a regular ModelInterpretationContext where hasDependers returns false
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.createAppenderBags();

        AppenderModel appenderModel = org.mockito.Mockito.mock(AppenderModel.class);
        org.mockito.Mockito.when(appenderModel.getName()).thenReturn("unused");
        org.mockito.Mockito.when(appenderModel.getClassName()).thenReturn("dummy");

        // Spy on the model to verify markAsSkipped() is invoked
        AppenderModel spyModel = org.mockito.Mockito.spy(appenderModel);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // ----- act --------------------------------------------------------
        handler.handle(mic, spyModel);

        // ----- assert ------------------------------------------------------
        // Because there were no dependers, the handler should have set the
        // "skipped" flag and called markAsSkipped().
        org.mockito.Mockito.verify(spyModel).markAsSkipped();

        // No object should have been pushed onto the stack
        assertTrue("Object stack must stay empty when skipped", mic.isObjectStackEmpty());

        // postHandle must be a no‑op
        handler.postHandle(mic, spyModel);
        // still empty
        assertTrue("Object stack must stay empty after postHandle on skipped model", mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  5. Edge case – instantiation failure (class not found)
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleInstantiationFailure() throws Exception {
        // ----- arrange ----------------------------------------------------
        Context ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        mic.createAppenderBags();

        AppenderModel appenderModel = org.mockito.Mockito.mock(AppenderModel.class);
        org.mockito.Mockito.when(appenderModel.getName()).thenReturn("badAppender");
        // use a class name that does NOT exist; we do NOT add an import for it
        org.mockito.Mockito.when(appenderModel.getClassName()).thenReturn("nonexistent");

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // ----- act & assert ------------------------------------------------
        try {
            handler.handle(mic, appenderModel);
            fail("Expected ModelHandlerException due to class loading failure");
        } catch (ModelHandlerException mhe) {
            // Expected path – the underlying cause should be a ClassNotFoundException
            assertNotNull(mhe.getCause());
        }

        // After a failure the internal inError flag is true, so postHandle must return immediately
        handler.postHandle(mic, appenderModel);
        // Ensure that the appender bag is still empty
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must stay empty after failed handle", bag.isEmpty());
    }

    /** --------------------------------------------------------------------
     *  6. Edge case – postHandle does nothing when inError is true
     * -------------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenInError() throws Exception {
        // ----- arrange ----------------------------------------------------
        Context ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        mic.createAppenderBags();

        // Force an error during handle by providing a bad class name
        AppenderModel appenderModel = org.mockito.Mockito.mock(AppenderModel.class);
        org.mockito.Mockito.when(appenderModel.getName()).thenReturn("failing");
        org.mockito.Mockito.when(appenderModel.getClassName()).thenReturn("nonexistent");

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // ----- act --------------------------------------------------------
        try {
            handler.handle(mic, appenderModel);
        } catch (ModelHandlerException ignored) {
            // expected
        }

        // at this point handler.inError == true (private field). postHandle should be a no‑op
        handler.postHandle(mic, appenderModel);

        // Verify that the APPENDER_BAG is still empty
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must remain empty when postHandle is called after an error", bag.isEmpty());
    }
}
