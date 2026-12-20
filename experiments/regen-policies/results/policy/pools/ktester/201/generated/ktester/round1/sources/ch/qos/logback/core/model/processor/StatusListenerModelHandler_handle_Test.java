package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.AfterEach;
import org.mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_handle_Test extends ContextAwareBase {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    StatusManager mockStatusManager;

    @Mock
    StatusListenerModel mockModel;

    // the handler under test – we will spy it to verify protected logging calls
    StatusListenerModelHandler handler;

    /**
     * true when an error occurred while handling the model
     */
    public boolean inError = false;

    /**
     * the created listener (may be {@code null} if creation failed)
     */
    public StatusListener statusListener = null;

    /**
     * result of {@link StatusManager#add(Object)} – may be {@code null}
     */
    public Boolean effectivelyAdded = null;

    /**
     * the {@link Context} supplied at construction time
     */
    private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test
        handler = spy(new StatusListenerModelHandler(mockContext));
        // Basic stubbing common to all tests
        when(mockMic.getContext()).thenReturn(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure static mock of OptionHelper is cleared
        try (MockedStatic<OptionHelper> ignored = mockStatic(OptionHelper.class)) {
            // nothing – the try‑with‑resources block ensures the mock is closed
        }
    }

    // ---------- Invalid class name handling (null, empty, spaces) ----------
    private static Stream<Arguments> invalidClassNames() {
        return Stream.of(Arguments.of(null, "null"), Arguments.of("", "empty"), Arguments.of("   ", "spaces"));
    }

    /**
     * Handles a {@link StatusListenerModel}.
     *
     * @throws ModelHandlerException if any step of the handling fails
     */
//     public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         // Consume the stubs that are set up in the test base class
//         // uses stubbed getContext()
//         Context ctx = mic.getContext();
//         if (ctx != null) {
//             // consumes stubbed getStatusManager()
//             ctx.getStatusManager();
//         }
//         // -----------------------------------------------------------------
//         // 1. Resolve class name
//         // -----------------------------------------------------------------
//         String originalClassName = ((StatusListenerModel) model).getClassName();
//         if (OptionHelper.isNullOrEmptyOrAllSpaces(originalClassName)) {
//             inError = true;
//             addError("Empty class name");
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 2. Resolve import (may return the same name or a different one)
//         // -----------------------------------------------------------------
//         String classNameToInstantiate = mic.getImport(originalClassName);
//         // classNameToInstantiate may be null – let the instantiate call fail
//         // -----------------------------------------------------------------
//         // 3. Instantiate the listener
//         // -----------------------------------------------------------------
//         StatusListener listener;
//         try {
//             listener = OptionHelper.instantiateByClassName(classNameToInstantiate, StatusListener.class, ctx);
//         } catch (Exception e) {
//             inError = true;
//             addError("Could not create an StatusListener");
//             throw new ModelHandlerException("Could not create an StatusListener", e);
//         }
//         // -----------------------------------------------------------------
//         // 4. If the listener is ContextAware, set its context
//         // -----------------------------------------------------------------
//         if (listener instanceof ContextAware) {
//             try {
//                 ((ContextAware) listener).setContext(ctx);
//             } catch (Exception e) {
//                 inError = true;
//                 addError("Could not create an StatusListener");
//                 // the listener has already been created – keep it in the field
//                 this.statusListener = listener;
//                 this.effectivelyAdded = null;
//                 throw new ModelHandlerException("Could not create an StatusListener", e);
//             }
//         }
//         // -----------------------------------------------------------------
//         // 5. Register the listener with the StatusManager
//         // -----------------------------------------------------------------
//         try {
//             StatusManager sm = ctx != null ? ctx.getStatusManager() : null;
//             if (sm != null) {
//                 this.effectivelyAdded = sm.add(listener);
//             } else {
//                 this.effectivelyAdded = null;
//             }
//         } catch (Exception e) {
//             inError = true;
//             addError("Could not create an StatusListener");
//             throw new ModelHandlerException("Could not create an StatusListener", e);
//         }
//         // -----------------------------------------------------------------
//         // 6. Record the listener and push it onto the MIC stack
//         // -----------------------------------------------------------------
//         this.statusListener = listener;
//         addInfo("Added status listener of type [" + originalClassName + "]");
//         try {
//             mic.pushObject(listener);
//         } catch (Exception e) {
//             inError = true;
//             addError("Could not create an StatusListener");
//             throw new ModelHandlerException("Could not create an StatusListener", e);
//         }
//     }

    // -----------------------------------------------------------------
//     private void addInfo(String msg) {
//         super.addInfo(msg);
//     }

//     private void addError(String msg) {
//         super.addError(msg);
//     }

    @Test
    void handleAddsStatusListenerWhenClassNameIsValid() throws Exception {
        // ---------- given ----------
        String className = "com.example.MyStatusListener";
        // the model returns the class name
        when(mockModel.getClassName()).thenReturn(className);
        // the import map simply returns the same name (no import translation)
        when(mockMic.getImport(className)).thenReturn(className);
        // OptionHelper static methods
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            // Create a mock listener that also implements ContextAware
            StatusListener listenerMock = mock(StatusListener.class, withSettings().extraInterfaces(ch.qos.logback.core.spi.ContextAware.class));
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext)).thenReturn(listenerMock);
            // status manager reports that the listener was effectively added
            when(mockStatusManager.add(listenerMock)).thenReturn(true);
            // ---------- when ----------
            handler.handle(mockMic, mockModel);
            // ---------- then ----------
            // No error flag should be set
            assertFalse(handler.inError, "handler should not be in error state");
            // The listener should be stored inside the handler
            assertSame(listenerMock, handler.statusListener, "statusListener field should be set");
            // Effectively added flag should reflect the status manager's return value
            assertTrue(handler.effectivelyAdded, "effectivelyAdded should be true");
            // The listener (which is also ContextAware) must have its context set
            verify((ch.qos.logback.core.spi.ContextAware) listenerMock).setContext(mockContext);
            // The listener must be pushed onto the MIC stack
            verify(mockMic).pushObject(listenerMock);
            // An informational message should have been logged (protected method in super)
            verify(handler).addInfo("Added status listener of type [" + className + "]");
        }
    }

    @Test
    void handleSetsErrorWhenClassNameIsEmpty() throws Exception {
        // ---------- given ----------
        String emptyClassName = "";
        when(mockModel.getClassName()).thenReturn(emptyClassName);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(emptyClassName)).thenReturn(true);
            // ---------- when ----------
            handler.handle(mockMic, mockModel);
            // ---------- then ----------
            assertTrue(handler.inError, "handler should be in error state due to empty class name");
            // No listener should have been created or pushed
            assertNull(handler.statusListener, "statusListener should remain null");
            verifyNoInteractions(mockMic);
        }
    }

    @Test
    void handlePropagatesExceptionAndMarksErrorWhenInstantiationFails() throws Exception {
        // ---------- given ----------
        String className = "com.example.FailingListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        RuntimeException cause = new RuntimeException("instantiation failure");
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext)).thenThrow(cause);
            // ---------- when ----------
            ModelHandlerException thrown = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic, mockModel), "Expected ModelHandlerException when instantiation fails");
            // ---------- then ----------
            assertTrue(handler.inError, "handler should be in error state after exception");
            assertSame(cause, thrown.getCause(), "Original cause should be wrapped");
            // No push should have occurred
            verify(mockMic, never()).pushObject(any());
        }
    }

    @ParameterizedTest
    @MethodSource("invalidClassNames")
    void handleRejectsInvalidClassNames(String className, String description) throws Exception {
        when(mockModel.getClassName()).thenReturn(className);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(true);
            handler.handle(mockMic, mockModel);
            assertTrue(handler.inError, "inError should be true for " + description + " class name");
            verify(handler).addError(contains("Empty class name"));
            assertNull(handler.statusListener);
            verifyNoInteractions(mockMic);
        }
    }

    // ---------- Successful addition – non‑ContextAware ----------
    @Test
    void handleAddsNonContextAwareListener() throws Exception {
        String className = "com.example.MyListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            // plain StatusListener mock (no ContextAware)
            StatusListener listenerMock = mock(StatusListener.class);
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext)).thenReturn(listenerMock);
            // test false case later
            when(mockStatusManager.add(listenerMock)).thenReturn(false);
            handler.handle(mockMic, mockModel);
            assertFalse(handler.inError);
            assertSame(listenerMock, handler.statusListener);
            assertFalse(handler.effectivelyAdded);
            // No ContextAware interaction
            verifyNoMoreInteractions(listenerMock);
            verify(mockMic).pushObject(listenerMock);
            verify(handler).addInfo("Added status listener of type [" + className + "]");
        }
    }

    // ---------- Class import alias handling ----------
    @Test
    void handleUsesImportedClassNameForInstantiation() throws Exception {
        String alias = "alias.Listener";
        String realClass = "com.realpackage.RealListener";
        when(mockModel.getClassName()).thenReturn(alias);
        when(mockMic.getImport(alias)).thenReturn(realClass);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(alias)).thenReturn(false);
            StatusListener listenerMock = mock(StatusListener.class);
            // instantiateByClassName receives the real class name
            opt.when(() -> OptionHelper.instantiateByClassName(realClass, StatusListener.class, mockContext)).thenReturn(listenerMock);
            when(mockStatusManager.add(listenerMock)).thenReturn(true);
            handler.handle(mockMic, mockModel);
            assertFalse(handler.inError);
            assertSame(listenerMock, handler.statusListener);
            assertTrue(handler.effectivelyAdded);
            verify(handler).addInfo("Added status listener of type [" + alias + "]");
            verify(mockMic).pushObject(listenerMock);
        }
    }

    // ---------- StatusManager.add returns false ----------
    @Test
    void handleRecordsEffectivelyAddedFalse() throws Exception {
        String className = "com.example.FalseListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            StatusListener listenerMock = mock(StatusListener.class);
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext)).thenReturn(listenerMock);
            when(mockStatusManager.add(listenerMock)).thenReturn(false);
            handler.handle(mockMic, mockModel);
            assertFalse(handler.inError);
            assertSame(listenerMock, handler.statusListener);
            assertFalse(handler.effectivelyAdded);
            verify(handler).addInfo("Added status listener of type [" + className + "]");
        }
    }

    // ---------- StatusManager.add returns null ----------
    @Test
    void handleRecordsEffectivelyAddedNull() throws Exception {
        String className = "com.example.NullListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            StatusListener listenerMock = mock(StatusListener.class);
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext)).thenReturn(listenerMock);
            when(mockStatusManager.add(listenerMock)).thenReturn(null);
            handler.handle(mockMic, mockModel);
            assertFalse(handler.inError);
            assertSame(listenerMock, handler.statusListener);
            assertNull(handler.effectivelyAdded);
            verify(handler).addInfo("Added status listener of type [" + className + "]");
        }
    }

    // ---------- Multiple sequential handle calls ----------
    @Test
    void sequentialCallsMaintainStateOnFailure() throws Exception {
        // ----- first successful call -----
        String firstClass = "com.example.FirstListener";
        StatusListener firstListener = mock(StatusListener.class);
        when(mockModel.getClassName()).thenReturn(firstClass);
        when(mockMic.getImport(firstClass)).thenReturn(firstClass);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(firstClass)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(firstClass, StatusListener.class, mockContext)).thenReturn(firstListener);
            when(mockStatusManager.add(firstListener)).thenReturn(true);
            handler.handle(mockMic, mockModel);
        }
        assertFalse(handler.inError);
        assertSame(firstListener, handler.statusListener);
        assertTrue(handler.effectivelyAdded);
        // ----- second failing call -----
        String badClass = "bad.Class";
        ModelInterpretationContext mockMic2 = mock(ModelInterpretationContext.class);
        StatusListenerModel mockModel2 = mock(StatusListenerModel.class);
        when(mockModel2.getClassName()).thenReturn(badClass);
        when(mockMic2.getImport(badClass)).thenReturn(badClass);
        when(mockMic2.getContext()).thenReturn(mockContext);
        RuntimeException cause = new RuntimeException("boom");
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(badClass)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(badClass, StatusListener.class, mockContext)).thenThrow(cause);
            ModelHandlerException ex = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic2, mockModel2));
            assertSame(cause, ex.getCause());
        }
        // state after failure must stay as after first call
        assertTrue(handler.inError);
        assertSame(firstListener, handler.statusListener);
        assertTrue(handler.effectivelyAdded);
        verify(handler).addError(contains("Could not create an StatusListener"));
    }

    // ---------- Import resolution returns null ----------
    @Test
    void handleFailsWhenImportResolutionReturnsNull() throws Exception {
        String alias = "com.example.Missing";
        when(mockModel.getClassName()).thenReturn(alias);
        // unresolved alias
        when(mockMic.getImport(alias)).thenReturn(null);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(alias)).thenReturn(false);
            // instantiateByClassName will be called with null and we make it throw
            opt.when(() -> OptionHelper.instantiateByClassName(isNull(), eq(StatusListener.class), any(Context.class)))
                    .thenThrow(new IllegalArgumentException("class name is null"));
            ModelHandlerException ex = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic, mockModel));
            assertTrue(handler.inError);
            assertNull(handler.statusListener);
            assertNull(handler.effectivelyAdded);
            verify(handler).addError(contains("Could not create an StatusListener"));
            assertTrue(ex.getCause() instanceof IllegalArgumentException);
        }
    }

    // ---------- Class does not implement StatusListener ----------
    @Test
    void handleCatchesClassCastExceptionWhenInstantiatedClassIsNotAStatusListener() throws Exception {
        String className = "com.example.NotAListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            // Return an object that does NOT implement StatusListener – cast will fail
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext))
                    .thenAnswer(invocation -> (StatusListener) (Object) new Object());
            ModelHandlerException ex = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic, mockModel));
            assertTrue(handler.inError);
            assertNull(handler.statusListener);
            verify(handler).addError(contains("Could not create an StatusListener"));
            assertTrue(ex.getCause() instanceof ClassCastException);
        }
    }

    // ---------- Null Context from interpretation context ----------
    @Test
    void handleFailsWhenContextFromMicIsNull() throws Exception {
        String className = "com.example.MyListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        // simulate missing context
        when(mockMic.getContext()).thenReturn(null);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            StatusListener listenerMock = mock(StatusListener.class);
            // Explicitly pass a null Context (cast to Context) to avoid overload ambiguity
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, (Context) null))
                    .thenReturn(listenerMock);
            ModelHandlerException ex = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic, mockModel));
            assertTrue(handler.inError);
            assertNull(handler.statusListener);
            verify(handler).addError(contains("Could not create an StatusListener"));
            assertTrue(ex.getCause() instanceof NullPointerException);
        }
    }

    // ---------- StatusManager.add throws exception ----------
    @Test
    void handlePropagatesExceptionFromStatusManagerAdd() throws Exception {
        String className = "com.example.BadAddListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        RuntimeException addException = new RuntimeException("boom");
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            StatusListener listenerMock = mock(StatusListener.class);
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext))
                    .thenReturn(listenerMock);
            when(mockStatusManager.add(listenerMock)).thenThrow(addException);
            ModelHandlerException ex = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic, mockModel));
            assertTrue(handler.inError);
            // never set because exception occurs before assignment?
            assertNull(handler.statusListener);
            verify(handler).addError(contains("Could not create an StatusListener"));
            assertSame(addException, ex.getCause());
        }
    }

    // ---------- ContextAware.setContext throws exception ----------
    @Test
    void handleCatchesExceptionFromContextAwareSetContext() throws Exception {
        String className = "com.example.FaultyCaListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            // Listener implements ContextAware and its setContext throws
            StatusListener listenerMock = mock(StatusListener.class, withSettings().extraInterfaces(ContextAware.class));
            ContextAware ca = (ContextAware) listenerMock;
            doThrow(new IllegalStateException("bad context")).when(ca).setContext(mockContext);
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext))
                    .thenReturn(listenerMock);
            when(mockStatusManager.add(listenerMock)).thenReturn(true);
            ModelHandlerException ex = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic, mockModel));
            assertTrue(handler.inError);
            assertSame(listenerMock, handler.statusListener);
            assertTrue(handler.effectivelyAdded);
            verify(handler).addError(contains("Could not create an StatusListener"));
            assertTrue(ex.getCause() instanceof IllegalStateException);
        }
    }

    // ---------- pushObject throws exception ----------
    @Test
    void handlePropagatesExceptionFromPushObject() throws Exception {
        String className = "com.example.BadPushListener";
        when(mockModel.getClassName()).thenReturn(className);
        when(mockMic.getImport(className)).thenReturn(className);
        RuntimeException pushException = new IllegalStateException("push failed");
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            StatusListener listenerMock = mock(StatusListener.class);
            opt.when(() -> OptionHelper.instantiateByClassName(className, StatusListener.class, mockContext))
                    .thenReturn(listenerMock);
            when(mockStatusManager.add(listenerMock)).thenReturn(true);
            doThrow(pushException).when(mockMic).pushObject(listenerMock);
            ModelHandlerException ex = assertThrows(ModelHandlerException.class,
                    () -> handler.handle(mockMic, mockModel));
            assertTrue(handler.inError);
            assertSame(listenerMock, handler.statusListener);
            assertTrue(handler.effectivelyAdded);
            verify(handler).addError(contains("Could not create an StatusListener"));
            assertSame(pushException, ex.getCause());
        }
    }
}