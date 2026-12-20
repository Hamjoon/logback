package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Factory method {@code makeInstance}</li>
 *   <li>Supported model class</li>
 *   <li>Successful handling of a well‑formed {@link StatusListenerModel}</li>
 *   <li>Error handling when the class name is missing</li>
 *   <li>Behaviour of {@code postHandle} in all relevant branches</li>
 *   <li>Private {@code isEffectivelyAdded} logic via reflection</li>
 * </ul>
 *
 * Real objects are used for the listener implementation; all other collaborators
 * ( {@link Context}, {@link StatusManager}, {@link ModelInterpretationContext},
 * {@link StatusListenerModel}) are created with Mockito to keep the tests focused
 * on the handler logic.
 */
public class StatusListenerModelHandlerTest {

    /** A tiny test listener that also implements {@link ContextAware} and {@link LifeCycle}. */
    public static class TestStatusListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        boolean started = false;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }

        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        @Override public void start() { started = true; }

        @Override public void stop() { /* no‑op */ }

        @Override public boolean isStarted() { return started; }
    }

    private Context mockContext;
    private StatusManager mockStatusManager;
    private ModelInterpretationContext mic;
    private StatusListenerModelHandler handler;

    @Before
    public void setUp() {
        // --------------------------------------------------------------------
        // Mock the Context and the StatusManager it returns.
        // --------------------------------------------------------------------
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // ModelInterpretationContext needs a Context – we give it the mock.
        // --------------------------------------------------------------------
        mic = new ModelInterpretationContext(mockContext);

        // --------------------------------------------------------------------
        // Create the handler under test.
        // --------------------------------------------------------------------
        handler = new StatusListenerModelHandler(mockContext);
    }

    // ------------------------------------------------------------------------
    // Helper to force a private field value via reflection.
    // ------------------------------------------------------------------------
    private void setInError(boolean value) throws Exception {
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.set(handler, value);
    }

    // ------------------------------------------------------------------------
    // Tests for static factory method and supported model class.
    // ------------------------------------------------------------------------
    @Test
    public void testMakeInstance_returnsCorrectType() {
        ModelHandlerBase instance = StatusListenerModelHandler.makeInstance(mockContext, null);
        assertThat(instance, instanceOf(StatusListenerModelHandler.class));
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(StatusListenerModel.class, handler.getSupportedModelClass());
    }

    // ------------------------------------------------------------------------
    // 1️⃣  handle() – error path: empty class name.
    // ------------------------------------------------------------------------
    @Test
    public void handle_emptyClassName_setsErrorFlag_andReturns() throws Exception {
        // Mock a StatusListenerModel that returns an empty class name.
        StatusListenerModel emptyModel = mock(StatusListenerModel.class);
        when(emptyModel.getClassName()).thenReturn("   "); // all spaces → treated as empty

        // Spy the handler to capture the calls to addError().
        StatusListenerModelHandler spyHandler = spy(handler);

        spyHandler.handle(mic, emptyModel);

        // Verify that the internal error flag was set.
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertTrue((Boolean) f.get(spyHandler));

        // Verify that an error message was recorded.
        verify(spyHandler).addError(contains("Empty class name for StatusListener"));
        // No object should be pushed onto the MIC stack.
        assertTrue(mic.isObjectStackEmpty());
    }

    // ------------------------------------------------------------------------
    // 2️⃣  handle() – successful creation, ContextAware injection, and stack push.
    // ------------------------------------------------------------------------
    @Test
    public void handle_validClass_createsListener_andPushesObject() throws Exception {
        // Provide the fully‑qualified name of the inner test listener.
        String listenerClassName = TestStatusListener.class.getName();

        // Mock a model that returns that class name.
        StatusListenerModel model = mock(StatusListenerModel.class);
        when(model.getClassName()).thenReturn(listenerClassName);

        // Mock the StatusManager.add() to return true (effectivelyAdded = true).
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.TRUE);

        // Spy the handler so we can verify the info message.
        StatusListenerModelHandler spyHandler = spy(handler);

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        spyHandler.handle(mic, model);

        // --------------------------------------------------------------------
        // Assertions.
        // --------------------------------------------------------------------
        // The listener instance should be stored inside the handler.
        java.lang.reflect.Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        Object storedListener = listenerField.get(spyHandler);
        assertThat(storedListener, instanceOf(TestStatusListener.class));

        // The listener must have received the context (ContextAware injection).
        TestStatusListener tsl = (TestStatusListener) storedListener;
        assertSame(mockContext, tsl.getContext());

        // The object stack of the MIC must contain the listener on top.
        assertFalse(mic.isObjectStackEmpty());
        assertSame(storedListener, mic.peekObject());

        // Verify that an informational message was logged.
        verify(spyHandler).addInfo(contains("Added status listener of type [" + listenerClassName + "]"));
    }

    // ------------------------------------------------------------------------
    // 3️⃣  postHandle() – when inError flag is true the method must be a no‑op.
    // ------------------------------------------------------------------------
    @Test
    public void postHandle_whenInErrorDoesNothing() throws Exception {
        // Put a dummy object on the MIC stack to ensure it would be touched
        // if the method were not early‑exited.
        mic.pushObject(new Object());

        // Force the private inError flag to true.
        setInError(true);

        // Spy the handler to verify that no warning or lifecycle start occurs.
        StatusListenerModelHandler spyHandler = spy(handler);

        spyHandler.postHandle(mic, mock(Model.class));

        // No interaction with addWarn or LifeCycle.start().
        verify(spyHandler, never()).addWarn(anyString());
        // The stack must stay untouched.
        assertFalse(mic.isObjectStackEmpty());
    }

    // ------------------------------------------------------------------------
    // 4️⃣  postHandle() – normal flow, listener implements LifeCycle and was added.
    // ------------------------------------------------------------------------
    @Test
    public void postHandle_effectivelyAddedAndLifeCycleStartsListener() throws Exception {
        // Prepare a real listener instance.
        TestStatusListener listener = new TestStatusListener();

        // Manually inject the listener and the effectivelyAdded flag into the handler.
        java.lang.reflect.Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        listenerField.set(handler, listener);

        java.lang.reflect.Field addedField = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
        addedField.setAccessible(true);
        addedField.set(handler, Boolean.TRUE);

        // Push the same listener onto the MIC stack.
        mic.pushObject(listener);

        // Call postHandle.
        handler.postHandle(mic, mock(Model.class));

        // The listener's start() must have been invoked.
        assertTrue(listener.isStarted());

        // The listener must have been popped from the stack.
        assertTrue(mic.isObjectStackEmpty());
    }

    // ------------------------------------------------------------------------
    // 5️⃣  postHandle() – stack top is NOT the listener → warning is emitted.
    // ------------------------------------------------------------------------
    @Test
    public void postHandle_mismatchObjectEmitsWarning() throws Exception {
        // Prepare a listener and set flags as in the previous test.
        TestStatusListener listener = new TestStatusListener();
        java.lang.reflect.Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        listenerField.set(handler, listener);
        java.lang.reflect.Field addedField = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
        addedField.setAccessible(true);
        addedField.set(handler, Boolean.TRUE);

        // Push a DIFFERENT object onto the stack.
        mic.pushObject(new Object());

        // Spy the handler to capture the warning.
        StatusListenerModelHandler spyHandler = spy(handler);
        spyHandler.postHandle(mic, mock(Model.class));

        // Verify that a warning was logged.
        verify(spyHandler).addWarn(contains("The object at the of the stack is not the statusListener"));
        // Stack should remain unchanged because the object was not popped.
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(1, mic.getObjectStack().size());
    }

    // ------------------------------------------------------------------------
    // 6️⃣  Private method isEffectivelyAdded – exercised via reflection.
    // ------------------------------------------------------------------------
    @Test
    public void isEffectivelyAdded_behaviour() throws Exception {
        java.lang.reflect.Method m = StatusListenerModelHandler.class.getDeclaredMethod("isEffectivelyAdded");
        m.setAccessible(true);

        // Case 1: field is null → false
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
        f.setAccessible(true);
        f.set(handler, null);
        assertFalse((Boolean) m.invoke(handler));

        // Case 2: field is Boolean.FALSE → false
        f.set(handler, Boolean.FALSE);
        assertFalse((Boolean) m.invoke(handler));

        // Case 3: field is Boolean.TRUE → true
        f.set(handler, Boolean.TRUE);
        assertTrue((Boolean) m.invoke(handler));
    }

    // ------------------------------------------------------------------------
    // 7️⃣  Integration‑style test: full handle → postHandle cycle.
    // ------------------------------------------------------------------------
    @Test
    public void fullCycle_successfulListenerLifecycle() throws Exception {
        // ----- arrange -------------------------------------------------------
        String listenerClass = TestStatusListener.class.getName();
        StatusListenerModel model = mock(StatusListenerModel.class);
        when(model.getClassName()).thenReturn(listenerClass);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.TRUE);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);
        handler.postHandle(mic, mock(Model.class));

        // ----- assert ---------------------------------------------------------
        // After postHandle the stack must be empty.
        assertTrue(mic.isObjectStackEmpty());

        // The listener must have been started.
        java.lang.reflect.Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        TestStatusListener tsl = (TestStatusListener) listenerField.get(handler);
        assertTrue(tsl.isStarted());

        // Verify that no warning was emitted.
        verify(handler, never()).addWarn(anyString());
    }
}
