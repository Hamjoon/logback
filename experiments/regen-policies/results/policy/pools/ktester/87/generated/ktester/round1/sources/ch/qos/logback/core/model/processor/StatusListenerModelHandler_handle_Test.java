package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_handle_Test {

    // shared mocks / objects
    @Mock
    Context mockContext;

    @Mock
    ch.qos.logback.core.status.StatusManager mockStatusManager;

    // real instance (spied for getImport)
    ModelInterpretationContext mic;

    // class under test
    StatusListenerModelHandler handler;

    // ----- dummy implementation used for the successful‑path test -----
//     public static class TestStatusListener implements StatusListener, ContextAware {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // ContextAware method (newer Logback versions)
        @Override
        public void addStatus(Status status) {
            // no‑op for test purposes
        }

        // LifeCycle methods – they are not used in the test, so keep them empty
//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        // Required by StatusListener
        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test purposes
        }
    }

    // ----- dummy listener implementations used in the tests -----
//     public static class MyListener implements StatusListener, ContextAware {

        private Context ctx;

        @Override
        public void setContext(Context c) {
            this.ctx = c;
        }

        @Override
        public Context getContext() {
            return this.ctx;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test purposes
        }
    }

    public static class PlainListener implements StatusListener {

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test purposes
        }
    }

//     public static class CtxAwareListener implements StatusListener, ContextAware {

        private Context ctx;

        @Override
        public void setContext(Context c) {
            this.ctx = c;
        }

        @Override
        public Context getContext() {
            return this.ctx;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test purposes
        }
    }

    /**
     * Listener whose {@code setContext} throws an exception.
     */
//     public static class CtxAwareListenerThrows implements StatusListener, ContextAware {

        @Override
        public void setContext(Context c) {
            throw new RuntimeException("context fail");
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test purposes
        }
    }

    /**
     * A class that does NOT implement {@link StatusListener}. Used to provoke a ClassCastException.
     */
    public static class WrongType {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Context returns a mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // StatusManager.add returns true (simulating successful addition)
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(true);
        // Real ModelInterpretationContext – we spy it so we can stub getImport()
        mic = spy(new ModelInterpretationContext(mockContext));
        // By default, getImport should return the same string that is passed.
        doAnswer(invocation -> invocation.getArgument(0)).when(mic).getImport(anyString());
        // Spy the handler to be able to verify protected addError/addInfo calls
        handler = spy(new StatusListenerModelHandler(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination
        reset(mockContext, mockStatusManager);
    }

    // -----------------------------------------------------------------------
    private StatusListenerModel mockModel(String className) {
        StatusListenerModel model = mock(StatusListenerModel.class);
        when(model.getClassName()).thenReturn(className);
        return model;
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> successfulListenerProvider() {
        return Stream.of(Arguments.of(MyListener.class.getName(), true, true), Arguments.of(PlainListener.class.getName(), false, true));
    }

    @Test
    void handleAddsStatusListenerWhenClassNameIsValid() throws Exception {
        // ----- arrange -----
        StatusListenerModel slModel = mock(StatusListenerModel.class);
        // fully‑qualified class name
        String fqcn = TestStatusListener.class.getName();
        when(slModel.getClassName()).thenReturn(fqcn);
        // ----- act -----
        handler.handle(mic, slModel);
        // ----- assert -----
        // No error flag should be set
        assertFalse(handler.inError, "handler should not be in error state");
        // Effectively added flag must be true (as mocked above)
        assertNotNull(handler.effectivelyAdded, "effectivelyAdded should have been set");
        assertTrue(handler.effectivelyAdded, "effectivelyAdded should be true");
        // The created listener must be an instance of our dummy class
        assertNotNull(handler.statusListener, "statusListener should have been instantiated");
        assertTrue(handler.statusListener instanceof TestStatusListener, "statusListener should be an instance of TestStatusListener");
        // ContextAware#setContext must have been called with the same context we supplied
        TestStatusListener casted = (TestStatusListener) handler.statusListener;
        assertSame(mockContext, casted.getContext(), "Context should have been injected into the StatusListener");
        // The listener must have been pushed onto the MIC stack
        assertSame(handler.statusListener, mic.peekObject(), "StatusListener should be the top object on the MIC stack");
    }

    @Test
    void handleSetsErrorWhenClassNameIsEmpty() throws Exception {
        // ----- arrange -----
        StatusListenerModel slModel = mock(StatusListenerModel.class);
        // whitespace only
        when(slModel.getClassName()).thenReturn("   ");
        // ----- act -----
        handler.handle(mic, slModel);
        // ----- assert -----
        assertTrue(handler.inError, "handler should be in error state for empty class name");
        assertNull(handler.statusListener, "no StatusListener should have been created");
        assertNull(handler.effectivelyAdded, "effectivelyAdded should remain null");
        // Stack must stay unchanged (empty)
        assertTrue(mic.objectStack.isEmpty(), "MIC object stack should remain empty");
    }

    @Test
    void handleThrowsModelHandlerExceptionWhenInstantiationFails() {
        // ----- arrange -----
        StatusListenerModel slModel = mock(StatusListenerModel.class);
        // Provide a class name that does not exist – OptionHelper will throw ClassNotFoundException
        when(slModel.getClassName()).thenReturn("non.existent.ClassName");
        // ----- act & assert -----
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, slModel), "Expected ModelHandlerException when class cannot be instantiated");
        // The handler must have recorded the error state
        assertTrue(handler.inError, "handler should be in error state after exception");
        assertNull(handler.statusListener, "statusListener should remain null after failure");
        assertNull(handler.effectivelyAdded, "effectivelyAdded should remain null after failure");
        // The original exception should be the cause
        assertNotNull(thrown.getCause(), "Cause of ModelHandlerException should be present");
    }

    @Test
    @DisplayName("Empty class name handling")
    void emptyClassName_isHandledGracefully() throws Exception {
        StatusListenerModel model = mockModel("");
        handler.handle(mic, model);
        assertTrue(handler.inError, "handler should be in error state");
        assertNull(handler.statusListener);
        assertNull(handler.effectivelyAdded);
        verify(handler).addError(contains("Empty class name for StatusListener"));
        // No object should have been pushed onto the stack
        assertTrue(mic.objectStack.isEmpty(), "object stack must stay empty");
    }

    @Test
    @DisplayName("Whitespace class name handling")
    void whitespaceClassName_isTreatedAsEmpty() throws Exception {
        // only spaces
        StatusListenerModel model = mockModel("   ");
        handler.handle(mic, model);
        assertTrue(handler.inError, "handler should be in error state for whitespace name");
        verify(handler).addError(contains("Empty class name for StatusListener"));
        assertTrue(mic.objectStack.isEmpty());
    }

    @Test
    @DisplayName("Successful addition – listener implements ContextAware")
    void successfulAddition_withContextAware() throws Exception {
        StatusListenerModel model = mockModel(MyListener.class.getName());
        handler.handle(mic, model);
        assertFalse(handler.inError);
        assertNotNull(handler.statusListener);
        assertTrue(handler.statusListener instanceof MyListener);
        assertTrue(handler.effectivelyAdded);
        // Context should have been injected
        MyListener listener = (MyListener) handler.statusListener;
        assertSame(mockContext, listener.getContext());
        // Listener must be on top of the MIC stack
        assertSame(handler.statusListener, mic.peekObject());
        verify(handler).addInfo(contains("Added status listener"));
    }

    @Test
    @DisplayName("Successful addition – listener does NOT implement ContextAware")
    void successfulAddition_withoutContextAware() throws Exception {
        StatusListenerModel model = mockModel(PlainListener.class.getName());
        handler.handle(mic, model);
        assertFalse(handler.inError);
        assertNotNull(handler.statusListener);
        assertTrue(handler.statusListener instanceof PlainListener);
        assertTrue(handler.effectivelyAdded);
        // No ContextAware interaction – nothing to verify
        assertSame(handler.statusListener, mic.peekObject());
        verify(handler).addInfo(contains("Added status listener"));
    }

    @Test
    @DisplayName("Import alias resolution")
    void importAlias_isResolvedBeforeInstantiation() throws Exception {
        // short name that will be resolved via getImport()
        String shortName = "MyAlias";
        String fqcn = MyListener.class.getName();
        // stub import resolution
        doReturn(fqcn).when(mic).getImport(eq(shortName));
        StatusListenerModel model = mockModel(shortName);
        handler.handle(mic, model);
        assertFalse(handler.inError);
        assertNotNull(handler.statusListener);
        assertTrue(handler.statusListener instanceof MyListener);
        MyListener listener = (MyListener) handler.statusListener;
        assertSame(mockContext, listener.getContext());
        verify(handler).addInfo(contains("Added status listener"));
    }

    @Test
    @DisplayName("Import returns null – leads to instantiation failure")
    void importReturnsNull_causesFailure() {
        // getImport returns null, causing OptionHelper.instantiateByClassName to fail
        doReturn(null).when(mic).getImport(anyString());
        StatusListenerModel model = mockModel("com.example.UnknownListener");
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        assertNull(handler.statusListener);
        assertNull(handler.effectivelyAdded);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertNotNull(ex.getCause());
    }

    @Test
    @DisplayName("Instantiation failure – class not found")
    void classNotFound_causesModelHandlerException() {
        StatusListenerModel model = mockModel("non.existent.ClassName");
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertNotNull(ex.getCause());
    }

    @Test
    @DisplayName("ClassCastException when instantiated object is not a StatusListener")
    void wrongType_causesClassCastException() {
        // Use the fully‑qualified name of WrongType (does not implement StatusListener)
        StatusListenerModel model = mockModel(WrongType.class.getName());
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertTrue(ex.getCause() instanceof ClassCastException);
    }

    @Test
    @DisplayName("Null Context handling")
    void nullContext_causesFailure() {
        // mic.getContext() returns null
        doReturn(null).when(mic).getContext();
        StatusListenerModel model = mockModel(MyListener.class.getName());
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    @Test
    @DisplayName("Null StatusManager handling")
    void nullStatusManager_causesFailure() {
        // Context returns null StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        StatusListenerModel model = mockModel(MyListener.class.getName());
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    @Test
    @DisplayName("StatusManager.add throws runtime exception")
    void statusManagerAddThrows_isHandled() {
        // make add() throw
        when(mockStatusManager.add(any(StatusListener.class))).thenThrow(new IllegalStateException("boom"));
        StatusListenerModel model = mockModel(MyListener.class.getName());
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
    }

    @Test
    @DisplayName("pushObject throws exception after successful creation")
    void pushObjectThrows_isHandled() throws Exception {
        // make pushObject throw
        doThrow(new IllegalStateException("push failed")).when(mic).pushObject(any());
        StatusListenerModel model = mockModel(MyListener.class.getName());
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
    }

    @Test
    @DisplayName("ContextAware#setContext throws exception")
    void contextAwareSetContextThrows_isHandled() throws Exception {
        // use listener that throws from setContext
        StatusListenerModel model = mockModel(CtxAwareListenerThrows.class.getName());
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(handler.inError);
        verify(handler).addError(contains("Could not create an StatusListener of type"));
        assertTrue(ex.getCause() instanceof RuntimeException);
    }

    @ParameterizedTest(name = "[{index}] class={0}, implements ContextAware={1}")
    @MethodSource("successfulListenerProvider")
    @DisplayName("Parameterized successful addition")
    void parameterizedSuccessfulAddition(String fqcn, boolean implementsContextAware, boolean expectedAddResult) throws Exception {
        // Adjust the mock for StatusManager.add according to expectedAddResult
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(expectedAddResult);
        StatusListenerModel model = mockModel(fqcn);
        handler.handle(mic, model);
        assertFalse(handler.inError);
        assertNotNull(handler.statusListener);
        assertEquals(expectedAddResult, handler.effectivelyAdded);
        assertSame(handler.statusListener, mic.peekObject());
        if (implementsContextAware) {
            // verify that setContext was called – we can check the injected context
            ContextAware ca = (ContextAware) handler.statusListener;
            assertSame(mockContext, ca.getContext());
        } else {
            // listener does not implement ContextAware – nothing to verify
            assertFalse(handler.statusListener instanceof ContextAware);
        }
        verify(handler).addInfo(contains("Added status listener"));
    }
}