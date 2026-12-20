package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_handle_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    StatusListenerModel mockModel;

    @Mock
    StatusManager mockStatusManager;

    // ----- object under test ------------------------------------------------
    private StatusListenerModelHandler handler;

    // -----------------------------------------------------------------------
    public static class DummyStatusListener implements StatusListener, ContextAware {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // ----- ContextAware required methods (no‑op) --------------------
        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for test
        }

        @Override
        public void addStatusEvent(Status status) {
            // intentionally empty
        }
    }

    /**
     * Implements only {@link StatusListener}.
     */
    public static class SimpleStatusListener implements StatusListener {

        // StatusListener implementation – no‑op for the tests
        @Override
        public void addStatusEvent(Status status) {
            // intentionally empty
        }
    }

    /**
     * Implements both interfaces but throws from {@code setContext}.
     */
    public static class ThrowingContextAwareListener implements StatusListener, ContextAware {

        @Override
        public void setContext(Context context) {
            throw new RuntimeException("setContext failed");
        }

        @Override
        public Context getContext() {
            return null;
        }

        // ----- ContextAware required methods (no‑op) --------------------
        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        // StatusListener implementation – no‑op for the tests
        @Override
        public void addStatusEvent(Status status) {
            // intentionally empty
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // the handler needs a real Context (the mock works because only
        // getStatusManager() is called)
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockMic.getContext()).thenReturn(mockContext);
        handler = new StatusListenerModelHandler(mockContext);
    }

    // -----------------------------------------------------------------------
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void handleAddsStatusListenerWhenClassNameIsValid() throws Exception {
        // arrange
        String className = DummyStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        // simulate import resolution (the handler calls ic.getImport)
        when(mockMic.getImport(className)).thenReturn(className);
        // the status manager should report that the listener was added
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.TRUE);
        // act
        handler.handle(mockMic, mockModel);
        // assert
        // verify that the listener was pushed onto the MIC stack
        verify(mockMic).pushObject(argThat(o -> o instanceof DummyStatusListener));
        // verify that the status manager was asked to add the listener
        verify(mockStatusManager).add(any(StatusListener.class));
        // verify that the listener (which is ContextAware) received the context
        // we capture the instance that was pushed and inspect it
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockMic).pushObject(captor.capture());
        Object pushed = captor.getValue();
        assertTrue(pushed instanceof ContextAware);
        assertSame(mockContext, ((ContextAware) pushed).getContext(), "Context should have been set on the listener");
    }

    @Test
    void handleDoesNothingWhenClassNameIsEmpty() throws Exception {
        // arrange
        when(mockModel.getClassName()).thenReturn("");
        // act
        handler.handle(mockMic, mockModel);
        // assert
        // no interaction with the context or status manager should happen
        verifyNoInteractions(mockMic);
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void handleThrowsModelHandlerExceptionWhenInstantiationFails() {
        // arrange
        String bogusClass = "non.existent.FooBar";
        when(mockModel.getClassName()).thenReturn(bogusClass);
        when(mockMic.getImport(bogusClass)).thenReturn(bogusClass);
        // act & assert
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        // the cause should be a ClassNotFoundException (or similar)
        assertNotNull(thrown.getCause(), "ModelHandlerException should wrap the original exception");
        assertTrue(thrown.getCause() instanceof ClassNotFoundException, "Root cause should be ClassNotFoundException");
        // ensure that no object was pushed onto the stack
        verify(mockMic, never()).pushObject(any());
        // ensure that the status manager was never called
        verifyNoInteractions(mockStatusManager);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Empty class name – handler records error and returns early")
    void emptyClassName() throws Exception {
        when(mockModel.getClassName()).thenReturn("");
        // the import is irrelevant because the handler returns before calling it
        handler.handle(mockMic, mockModel);
        assertTrue(handler.inError, "inError must be true");
        // No interaction with the status manager or MIC stack
        verifyNoInteractions(mockMic);
        verifyNoInteractions(mockStatusManager);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Successful creation of a listener that does NOT implement ContextAware")
    void successfulCreationWithoutContextAware() throws Exception {
        String className = SimpleStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.TRUE);
        handler.handle(mockMic, mockModel);
        // verify pushObject received the correct instance
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockMic).pushObject(captor.capture());
        Object pushed = captor.getValue();
        assertTrue(pushed instanceof SimpleStatusListener, "Pushed object must be SimpleStatusListener");
        // verify add was called and the listener is not ContextAware
        verify(mockStatusManager).add(any(StatusListener.class));
        assertFalse(pushed instanceof ContextAware, "Listener should not be ContextAware");
        // internal state checks
        assertFalse(handler.inError, "inError must be false");
        assertEquals(Boolean.TRUE, handler.effectivelyAdded);
        assertNotNull(handler.statusListener);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Successful creation of a listener that implements ContextAware")
    void successfulCreationWithContextAware() throws Exception {
        String className = DummyStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.FALSE);
        handler.handle(mockMic, mockModel);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockMic).pushObject(captor.capture());
        Object pushed = captor.getValue();
        assertTrue(pushed instanceof DummyStatusListener, "Pushed object must be DummyStatusListener");
        // ContextAware should have received the handler's context
        assertSame(mockContext, ((ContextAware) pushed).getContext(), "Context should be set on the ContextAware listener");
        assertFalse(handler.inError);
        assertEquals(Boolean.FALSE, handler.effectivelyAdded);
        assertNotNull(handler.statusListener);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Instantiation failure – ClassNotFoundException wrapped in ModelHandlerException")
    void instantiationFailure() {
        String bogus = "non.existent.FooBar";
        when(mockModel.getClassName()).thenReturn(bogus);
        when(mockMic.getImport(bogus)).thenReturn(bogus);
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError, "inError must be true after failure");
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof ClassNotFoundException, "Root cause should be ClassNotFoundException");
        verify(mockMic, never()).pushObject(any());
        verifyNoInteractions(mockStatusManager);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Import returns null – leads to IllegalArgumentException wrapped")
    void importReturnsNull() {
        String className = "com.example.Missing";
        when(mockModel.getClassName()).thenReturn(className);
        // import yields null
        when(mockMic.getImport(className)).thenReturn(null);
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError);
        assertNotNull(ex.getCause());
        // OptionHelper.instantiateByClassName(null, …) throws IllegalArgumentException
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("StatusManager.add throws RuntimeException – handled as ModelHandlerException")
    void statusManagerAddThrows() {
        String className = SimpleStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        when(mockStatusManager.add(any(StatusListener.class))).thenThrow(new RuntimeException("boom"));
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof RuntimeException);
        assertEquals("boom", ex.getCause().getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Passing a model of the wrong type results in ClassCastException")
    void modelTypeMismatch() {
        // not a StatusListenerModel
        Model wrongModel = mock(Model.class);
        // No stubbing needed – the cast will fail before any interaction
        assertThrows(ClassCastException.class, () -> handler.handle(mockMic, wrongModel));
        // The handler's state must remain untouched
        assertFalse(handler.inError);
        assertNull(handler.effectivelyAdded);
        assertNull(handler.statusListener);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("StatusManager.add returns null – handler proceeds normally")
    void statusManagerAddReturnsNull() throws Exception {
        String className = SimpleStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(null);
        handler.handle(mockMic, mockModel);
        verify(mockMic).pushObject(any());
        assertFalse(handler.inError);
        assertNull(handler.effectivelyAdded, "effectivelyAdded should be null when add returns null");
        assertNotNull(handler.statusListener);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Class name with surrounding whitespace is not considered empty")
    void whitespaceClassName() throws Exception {
        String raw = "   " + SimpleStatusListener.class.getName() + "   ";
        // what import will return
        String trimmed = SimpleStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(raw);
        when(mockMic.getImport(raw)).thenReturn(trimmed);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.TRUE);
        handler.handle(mockMic, mockModel);
        verify(mockMic).pushObject(any());
        assertFalse(handler.inError);
        assertEquals(Boolean.TRUE, handler.effectivelyAdded);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Import returns empty string – leads to IllegalArgumentException")
    void importReturnsEmptyString() {
        String className = "com.example.EmptyImport";
        when(mockModel.getClassName()).thenReturn(className);
        // empty string
        when(mockMic.getImport(className)).thenReturn("");
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Null Context from ModelInterpretationContext causes NullPointerException")
    void nullContextFromMic() {
        String className = SimpleStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        // null context
        when(mockMic.getContext()).thenReturn(null);
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Null StatusManager from Context causes NullPointerException")
    void nullStatusManager() {
        String className = SimpleStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        // null status manager
        when(mockContext.getStatusManager()).thenReturn(null);
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Exception thrown by ContextAware.setContext is wrapped")
    void contextAwareSetContextThrows() {
        String className = ThrowingContextAwareListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.TRUE);
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof RuntimeException);
        assertEquals("setContext failed", ex.getCause().getMessage());
        // verify that pushObject was never called because the exception occurs before it
        verify(mockMic, never()).pushObject(any());
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Exception thrown by ModelInterpretationContext.pushObject is wrapped")
    void pushObjectThrows() {
        String className = SimpleStatusListener.class.getName();
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(Boolean.TRUE);
        doThrow(new IllegalStateException("push failed")).when(mockMic).pushObject(any());
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, mockModel));
        assertTrue(handler.inError);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("push failed", ex.getCause().getMessage());
    }
}
