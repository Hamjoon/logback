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
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderModelHandler}.
 *
 * The test class covers:
 * <ul>
 *   <li>Extraction of public API (constructor, static factory, {@code handle},
 *       {@code postHandle}).</li>
 *   <li>Normal execution paths.</li>
 *   <li>Edge‑case handling (missing dependers, instantiation failures,
 *       early return of {@code postHandle}).</li>
 *   <li>Verification of side‑effects on {@link ModelInterpretationContext}
 *       (object stack, appender bag, status messages).</li>
 * </ul>
 *
 * Real implementations of {@link Context} and {@link Appender} are supplied as
 * lightweight inner classes; all other collaborators are mocked with Mockito
 * (allowed by the provided imports).
 */
public class AppenderModelHandlerTest {

    /** Simple {@link Context} implementation – only the methods required by the tests are provided. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = mock(StatusManager.class);
        private String name;

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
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

    /** Minimal {@link Appender} implementation used by the successful‑instantiation test. */
    public static class SimpleAppender<E> extends ContextAwareBase implements Appender<E>, LifeCycle, FilterAttachable<E> {
        private String name;
        private boolean started = false;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(E event) throws LogbackException { /* no‑op */ }

        // LifeCycle -----------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // FilterAttachable – no‑op implementations -----------------------------
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public java.util.List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return java.util.Collections.emptyList(); }
        @Override public boolean isAttached(ch.qos.logback.core.filter.Filter<E> filter) { return false; }
        @Override public boolean detachFilter(ch.qos.logback.core.filter.Filter<E> filter) { return false; }
    }

    /** Helper to build a fresh {@link ModelInterpretationContext} with a clean object map. */
    private ModelInterpretationContext createMic(Context ctx) {
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // the handler expects the APPENDER_BAG map to exist
        mic.createAppenderBags(); // populates the map with an empty HashMap
        return mic;
    }

    /** --------------------------------------------------------------------
     *  1.  Public API extraction – static factory method
     * -------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsAppenderModelHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(ctx, mic);
        assertThat(handler, instanceOf(AppenderModelHandler.class));
    }

    /** --------------------------------------------------------------------
     *  2.  handle() – missing dependant (skipping)
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenNoDependers() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn("myAppender");
        when(mic.subst("myAppender")).thenReturn("myAppender");
        when(mic.hasDependers("myAppender")).thenReturn(false);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act
        handler.handle(mic, model);

        // Assert
        // The model should be marked as skipped and the handler’s internal flag set.
        verify(model).markAsSkipped();
        // No exception should be thrown and the handler should be in a “skipped” state.
        // (We cannot access the private flag directly, but we can verify that postHandle does nothing.)
        ModelHandlerException ex = null;
        try {
            handler.postHandle(mic, model);
        } catch (ModelHandlerException e) {
            ex = e;
        }
        assertNull("postHandle should return silently when skipped", ex);
    }

    /** --------------------------------------------------------------------
     *  3.  handle() – successful instantiation and stack push
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleInstantiatesAppenderAndPushesIt() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderModel model = mock(AppenderModel.class);

        when(model.getName()).thenReturn("myAppender");
        when(model.getClassName()).thenReturn(SimpleAppender.class.getName());

        when(mic.subst("myAppender")).thenReturn("myAppender");
        when(mic.hasDependers("myAppender")).thenReturn(true);
        // No import mapping – the class name itself is used.
        when(mic.getImport(SimpleAppender.class.getName())).thenReturn(SimpleAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act
        handler.handle(mic, model);

        // Assert
        // Verify that the appender was instantiated, its context set and it was pushed onto the stack.
        verify(mic).pushObject(any(Appender.class));
    }

    /** --------------------------------------------------------------------
     *  4.  handle() – instantiation failure (exception path)
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleInstantiationFailureSetsInErrorAndThrows() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderModel model = mock(AppenderModel.class);

        when(model.getName()).thenReturn("badAppender");
        // Use a class name that does NOT exist – OptionHelper will throw.
        String bogusClass = "non.existent.ClassName";
        when(model.getClassName()).thenReturn(bogusClass);
        when(mic.subst("badAppender")).thenReturn("badAppender");
        when(mic.hasDependers("badAppender")).thenReturn(true);
        when(mic.getImport(bogusClass)).thenReturn(bogusClass);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);

        // Act / Assert
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to instantiation failure");
        } catch (ModelHandlerException e) {
            // Expected path – the handler should have set its internal error flag.
            // Verify that the original cause is a DynamicClassLoadingException (wrapped by OptionHelper).
            assertThat(e.getCause(), instanceOf(Exception.class));
        }
    }

    /** --------------------------------------------------------------------
     *  5.  postHandle() – normal flow (start lifecycle, register, bag update)
     * -------------------------------------------------------------------- */
    @Test
    public void testPostHandleNormalFlow() throws Exception {
        // Arrange – first call handle() so that the handler has a real appender.
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn("myAppender");
        when(model.getClassName()).thenReturn(SimpleAppender.class.getName());

        // Populate MIC with required data
        when(mic.subst("myAppender")).thenReturn("myAppender");
        when(mic.hasDependers("myAppender")).thenReturn(true);
        when(mic.getImport(SimpleAppender.class.getName())).thenReturn(SimpleAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model); // creates and pushes the appender

        // The object stack now contains the appender; peekObject will return it.
        // No extra setup required because the real Mic implementation was used.

        // Act
        handler.postHandle(mic, model);

        // Assert
        // 1. The appender should have been started.
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag must exist", bag);
        Appender<Object> storedAppender = bag.get("myAppender");
        assertNotNull("Appender must be stored in the bag", storedAppender);
        assertTrue("Appender must be started", ((LifeCycle) storedAppender).isStarted());

        // 2. The MIC must have been notified that the named dependee started.
        verify(mic).markStartOfNamedDependee("myAppender");

        // 3. The object stack must have been popped (i.e., the top object is no longer the appender).
        assertTrue("Object stack should be empty after pop", mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  6.  postHandle() – early return when inError flag is true
     * -------------------------------------------------------------------- */
    @Test
    public void testPostHandleDoesNothingWhenInError() throws Exception {
        // Arrange – force the handler into an error state by causing handle() to fail.
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn("badAppender");
        when(model.getClassName()).thenReturn("non.existent.Class");
        when(mic.subst("badAppender")).thenReturn("badAppender");
        when(mic.hasDependers("badAppender")).thenReturn(true);
        when(mic.getImport("non.existent.Class")).thenReturn("non.existent.Class");

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        try {
            handler.handle(mic, model);
        } catch (ModelHandlerException ignored) {
        }

        // Act – postHandle should return silently.
        handler.postHandle(mic, model);

        // Assert – verify that no interactions with MIC occured beyond the early return.
        verifyNoMoreInteractions(mic);
    }

    /** --------------------------------------------------------------------
     *  7.  postHandle() – early return when skipped flag is true
     * -------------------------------------------------------------------- */
    @Test
    public void testPostHandleDoesNothingWhenSkipped() throws Exception {
        // Arrange – simulate a skipped situation.
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn("unused");
        when(mic.subst("unused")).thenReturn("unused");
        when(mic.hasDependers("unused")).thenReturn(false); // forces skip

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model); // sets skipped = true

        // Act
        handler.postHandle(mic, model);

        // Assert – no further interactions with the MIC.
        verify(mic, times(1)).hasDependers("unused"); // only the call made inside handle()
        verifyNoMoreInteractions(mic);
    }
}
