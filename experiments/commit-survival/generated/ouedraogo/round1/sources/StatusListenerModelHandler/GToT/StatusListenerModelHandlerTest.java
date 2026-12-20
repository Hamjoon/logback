package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link StatusListenerModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction and the static factory method</li>
 *   <li>normal handling of a valid {@link StatusListenerModel}</li>
 *   <li>error handling when the class name is missing or cannot be instantiated</li>
 *   <li>post‑handle behaviour for the different internal states (error, not‑added,
 *       life‑cycle start, stack‑mismatch)</li>
 * </ul>
 *
 * Real objects are used wherever possible; only the {@link Context} and
 * {@link StatusManager} are mocked because they are infrastructure interfaces
 * that would otherwise require a large amount of boiler‑plate code.
 */
public class StatusListenerModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used by the tests
     *  --------------------------------------------------------------------- */

    /**
     * Minimal {@link StatusListener} that also implements {@link LifeCycle}
     * and {@link ContextAware}.  Extending {@link ContextAwareBase} gives us
     * a concrete implementation of the {@code ContextAware} contract.
     */
    public static class TestListener extends ContextAwareBase
            implements StatusListener, LifeCycle {

        private boolean started = false;

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for the test
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /**
     * A {@link StatusListenerModel} whose {@code getClassName()} returns a
     * value supplied by the test.  The real {@code ComponentModel} in Logback
     * already provides a {@code getClassName()} method – we simply expose a
     * constructor for convenience.
     */
    public static class DummyStatusListenerModel extends StatusListenerModel {
        private final String className;

        public DummyStatusListenerModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /** -----------------------------------------------------------------------
     *  1.  Construction / static factory
     *  --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndMakeInstance() {
        Context mockContext = Mockito.mock(Context.class);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        assertNotNull(handler);
        assertSame(mockContext, handler.getContext());

        ModelHandlerBase fromFactory = StatusListenerModelHandler.makeInstance(mockContext,
                new ModelInterpretationContext(mockContext));
        assertTrue(fromFactory instanceof StatusListenerModelHandler);
    }

    /** -----------------------------------------------------------------------
     *  2.  Normal handling of a valid StatusListener
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleValidListener() throws Exception {
        // -------------------------------------------------
        // prepare mocks
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        // the add(StatusListener) method that the handler uses returns Boolean.TRUE
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.add(Mockito.any(StatusListener.class))).thenReturn(Boolean.TRUE);

        // -------------------------------------------------
        // interpretation context that uses the mocked Context
        // -------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // -------------------------------------------------
        // model describing the listener we want to instantiate
        // -------------------------------------------------
        String listenerClass = TestListener.class.getName();
        DummyStatusListenerModel model = new DummyStatusListenerModel(listenerClass);

        // -------------------------------------------------
        // the handler under test
        // -------------------------------------------------
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.handle(mic, model);

        // -------------------------------------------------
        // verify that the listener was instantiated and pushed
        // -------------------------------------------------
        Object top = mic.peekObject();
        assertThat(top, instanceOf(TestListener.class));
        // the internal flag “inError” must be false – we reach it via reflection
        java.lang.reflect.Field inErrorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertFalse(inErrorField.getBoolean(handler));
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge case – empty class name
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleEmptyClassName() throws Exception {
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DummyStatusListenerModel model = new DummyStatusListenerModel(""); // empty

        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.handle(mic, model);

        // the handler must have recorded an error and set inError = true
        java.lang.reflect.Field inErrorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertTrue(inErrorField.getBoolean(handler));

        // nothing must have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());
    }

    /** -----------------------------------------------------------------------
     *  4.  Edge case – class cannot be instantiated
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleInvalidClassName() {
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DummyStatusListenerModel model = new DummyStatusListenerModel("non.existent.ClassName");

        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException");
        } catch (ModelHandlerException e) {
            // expected
        }

        // verify that the handler is now in error state
        try {
            java.lang.reflect.Field inErrorField = StatusListenerModelHandler.class.getDeclaredField("inError");
            inErrorField.setAccessible(true);
            assertTrue(inErrorField.getBoolean(handler));
        } catch (ReflectiveOperationException ex) {
            fail("Reflection failed: " + ex);
        }

        // stack must still be empty
        assertTrue(mic.isObjectStackEmpty());
    }

    /** -----------------------------------------------------------------------
     *  5.  postHandle – normal life‑cycle start and stack pop
     *  --------------------------------------------------------------------- */

    @Test
    public void testPostHandleNormalFlow() throws Exception {
        // -------------------------------------------------
        // mocks for Context & StatusManager
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.add(Mockito.any(StatusListener.class))).thenReturn(Boolean.TRUE);

        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DummyStatusListenerModel model = new DummyStatusListenerModel(TestListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.handle(mic, model);               // pushes the listener

        // -------------------------------------------------
        // now invoke postHandle
        // -------------------------------------------------
        handler.postHandle(mic, model);

        // the listener must have been started
        Object top = mic.peekObject(); // after pop the stack is empty, so peek returns null
        assertTrue(mic.isObjectStackEmpty());

        // retrieve the listener instance that was created
        java.lang.reflect.Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        TestListener listener = (TestListener) listenerField.get(handler);
        assertTrue(listener.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  6.  postHandle – handler already in error state
     *  --------------------------------------------------------------------- */

    @Test
    public void testPostHandleWhenInError() throws Exception {
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DummyStatusListenerModel model = new DummyStatusListenerModel(""); // will cause error

        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.handle(mic, model); // puts handler into error state

        // ensure error flag is true
        java.lang.reflect.Field inErrorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertTrue(inErrorField.getBoolean(handler));

        // stack is empty – postHandle must return silently
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());
    }

    /** -----------------------------------------------------------------------
     *  7.  postHandle – listener not effectively added (StatusManager returns false)
     *  --------------------------------------------------------------------- */

    @Test
    public void testPostHandleNotEffectivelyAdded() throws Exception {
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        // simulate a StatusManager that returns FALSE for the add() call
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.add(Mockito.any(StatusListener.class))).thenReturn(Boolean.FALSE);

        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DummyStatusListenerModel model = new DummyStatusListenerModel(TestListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.handle(mic, model); // pushes listener, but effectivelyAdded = false

        // invoke postHandle – listener should NOT be started
        handler.postHandle(mic, model);

        java.lang.reflect.Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        TestListener listener = (TestListener) listenerField.get(handler);
        assertFalse(listener.isStarted());

        // the listener must still have been popped because the stack logic is
        // independent of the “effectivelyAdded” flag.
        assertTrue(mic.isObjectStackEmpty());
    }

    /** -----------------------------------------------------------------------
     *  8.  postHandle – stack top is NOT the listener (warn condition)
     *  --------------------------------------------------------------------- */

    @Test
    public void testPostHandleStackMismatch() throws Exception {
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.add(Mockito.any(StatusListener.class))).thenReturn(Boolean.TRUE);

        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DummyStatusListenerModel model = new DummyStatusListenerModel(TestListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.handle(mic, model); // pushes the listener

        // push an extra object so the top of the stack is no longer the listener
        Object bogus = new Object();
        mic.pushObject(bogus);

        // invoke postHandle – should log a warning and leave the listener on the stack
        handler.postHandle(mic, model);

        // the top of the stack must be the bogus object we pushed
        assertSame(bogus, mic.peekObject());

        // the listener is still somewhere deeper in the stack; we verify that it
        // was not popped by checking stack size (should be 2)
        assertEquals(2, mic.getObjectStack().size());
    }

    /** -----------------------------------------------------------------------
     *  9.  Private helper – isEffectivelyAdded (indirectly exercised)
     *  --------------------------------------------------------------------- */

    @Test
    public void testIsEffectivelyAddedLogic() throws Exception {
        // we reach the private method via reflection to assert its contract
        StatusListenerModelHandler handler = new StatusListenerModelHandler(Mockito.mock(Context.class));

        java.lang.reflect.Method m = StatusListenerModelHandler.class.getDeclaredMethod("isEffectivelyAdded");
        m.setAccessible(true);

        // initially the field is null → method returns false
        assertFalse((Boolean) m.invoke(handler));

        // set the field to Boolean.TRUE and verify true
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
        f.setAccessible(true);
        f.set(handler, Boolean.TRUE);
        assertTrue((Boolean) m.invoke(handler));

        // set to Boolean.FALSE and verify false
        f.set(handler, Boolean.FALSE);
        assertFalse((Boolean) m.invoke(handler));
    }
}
