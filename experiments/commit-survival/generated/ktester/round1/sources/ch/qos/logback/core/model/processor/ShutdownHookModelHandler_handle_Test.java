import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_handle_Test {

    // Context is only used as a holder,
    @Mock
    Context mockContext;

    // Mic is heavily mocked – we only need
    @Mock
    ModelInterpretationContext mockMic;

    // Class under test
//     ShutdownHookModelHandler handler;

//     class CustomHook extends ShutdownHookBase {
    }

//     class MyHook extends ShutdownHookBase {
    }

//     class CustomHook extends ShutdownHookBase {
    }

//     class MyHook extends ShutdownHookBase {
    }

//     class CustomHook extends ShutdownHookBase {
    }

//     class MyHook extends ShutdownHookBase {
    }

    // Helper classes used in the tests
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for every test.
//         handler = new ShutdownHookModelHandler(mockContext);
        // By default the MIC returns the class name unchanged.
        when(mockMic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        // No‑op for pushObject – we only want to capture the argument later.
        doNothing().when(mockMic).pushObject(any());
        // By default the MIC returns the class name unchanged (duplicate, kept for original intent).
        when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
        // pushObject is a void method – we just want to capture the argument later.
        doNothing().when(mockMic).pushObject(any());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so that each test starts with a clean slate.
        clearInvocations(mockMic);
        // Reset mock interactions for the next test.
        clearInvocations(mockMic);
    }

    /**
     * Creates a fresh handler wrapped in a Mockito spy so that the protected
     * logging methods (addInfo, addWarn, addError) can be verified.
     */
//     private ShutdownHookModelHandler spyHandler() {
//         ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
//         return spy(handler);
//     }

    private static Stream<Arguments> nullOrEmptyClassNames() {
        return Stream.of(Arguments.of(((String) (null))), Arguments.of(""));
    }

//     @Test
//     void handle_usesDefaultShutdownHook_whenClassNameIsNull() {
//         // GIVEN
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         // triggers default path
//         when(model.getClassName()).thenReturn(null);
//         // WHEN
//         handler.handle(mockMic, model);
//         // THEN
//         // The handler should have created a hook and pushed it onto the MIC.
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(mockMic, times(1)).pushObject(captor.capture());
//         Object pushed = captor.getValue();
//         assertTrue(pushed instanceof ShutdownHookBase, "Pushed object must be a ShutdownHookBase implementation");
//         assertFalse(handler.inError, "Handler must not be in error state");
//     }

//     @Test
//     void handle_renamesOldShutdownHookClass_andPushesDefaultHook() {
//         // GIVEN
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
//         ShutdownHookModelHandler handler = spyHandler();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(new DefaultShutdownHook());
//             // WHEN
//             handler.handle(mockMic, model);
//         }
//         // THEN
//         verify(handler, times(1)).addWarn(eq(ShutdownHookModelHandler.RENAME_WARNING));
//         verify(handler, times(1)).addWarn(eq("Please use the new class name"));
//         verify(handler, times(1)).addInfo(contains(ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME));
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(mockMic, times(1)).pushObject(captor.capture());
//         assertTrue(captor.getValue() instanceof DefaultShutdownHook, "Pushed object must be DefaultShutdownHook");
//         assertFalse(handler.inError, "Handler should not be in error state");
//     }

//     @Test
//     void handle_usesExplicitValidClassName() {
//         // GIVEN
//         String customClass = "com.example.CustomHook";
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(customClass);
//         // mock a custom hook that extends ShutdownHookBase
//         class CustomHook extends ShutdownHookBase {
//         }
//         ShutdownHookModelHandler handler = spyHandler();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(customClass), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(new CustomHook());
//             // WHEN
//             handler.handle(mockMic, model);
//         }
//         // THEN
//         verify(handler, times(1)).addInfo(contains(customClass));
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addError(anyString());
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(mockMic, times(1)).pushObject(captor.capture());
//         assertTrue(captor.getValue() instanceof CustomHook, "Pushed object must be the custom hook");
//         assertFalse(handler.inError, "Handler should not be in error state");
//     }

    @Test
    void handle_setsErrorFlag_andDoesNotPush_whenClassIsIncompatible() {
        // GIVEN
        // java.lang.String does exist but does NOT extend ShutdownHookBase → error.
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn("java.lang.String");
        // WHEN
        handler.handle(mockMic, model);
        // THEN
        assertTrue(handler.inError, "Handler must be in error state after failure");
        verify(mockMic, never()).pushObject(any());
    }

//     @ParameterizedTest(name = "handle_usesDefaultShutdownHook_whenClassNameIs_{0}")
//     @MethodSource("nullOrEmptyClassNames")
//     void handle_usesDefaultShutdownHook_whenClassNameIsNullOrEmpty(String className) {
//         // GIVEN
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ShutdownHookModelHandler handler = spyHandler();
//         // mock static OptionHelper.instantiateByClassName to return a DefaultShutdownHook instance
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(new DefaultShutdownHook());
//             // WHEN
//             handler.handle(mockMic, model);
//         }
//         // THEN
//         // verify logging
//         verify(handler, times(1)).addInfo(contains(("Assuming className [" + ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME) + "]"));
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addError(anyString());
//         // verify that a hook was pushed
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(mockMic, times(1)).pushObject(captor.capture());
//         assertTrue(captor.getValue() instanceof ShutdownHookBase, "Pushed object must be a ShutdownHookBase");
//         // error flag must stay false
//         assertFalse(handler.inError, "Handler should not be in error state");
//     }

//     @Test
//     void handle_importAlias_resolvesAndInstantiates() {
//         // GIVEN
//         String alias = "MyHook";
//         String fqcn = "com.example.MyHook";
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(alias);
//         when(mockMic.getImport(alias)).thenReturn(fqcn);
//         // simple custom hook extending ShutdownHookBase
//         class MyHook extends ShutdownHookBase {
//         }
//         ShutdownHookModelHandler handler = spyHandler();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(fqcn), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(new MyHook());
//             // WHEN
//             handler.handle(mockMic, model);
//         }
//         // THEN
//         verify(handler, times(1)).addInfo(contains(fqcn));
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addError(anyString());
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(mockMic, times(1)).pushObject(captor.capture());
//         assertTrue(captor.getValue() instanceof MyHook, "Pushed object must be MyHook");
//         assertFalse(handler.inError, "Handler should not be in error state");
//     }

//     @Test
//     void handle_classNotFound_setsErrorAndDoesNotPush() {
//         // GIVEN
//         String missingClass = "non.existent.Hook";
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(missingClass);
//         ShutdownHookModelHandler handler = spyHandler();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(missingClass), eq(ShutdownHookBase.class), eq(mockContext))).thenThrow(new DynamicClassLoadingException("not found"));
//             // WHEN
//             handler.handle(mockMic, model);
//         }
//         // THEN
//         verify(handler, times(1)).addError(contains(("Could not create a shutdown hook of type [" + missingClass) + "]"), any(DynamicClassLoadingException.class));
//         assertTrue(handler.inError, "Handler must be in error state");
//         verify(mockMic, never()).pushObject(any());
//     }

//     @Test
//     void handle_incompatibleClass_setsErrorAndDoesNotPush() {
//         // GIVEN
//         String incompatible = "java.lang.String";
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(incompatible);
//         ShutdownHookModelHandler handler = spyHandler();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(incompatible), eq(ShutdownHookBase.class), eq(mockContext))).thenThrow(new IncompatibleClassException("not a ShutdownHookBase"));
//             // WHEN
//             handler.handle(mockMic, model);
//         }
//         // THEN
//         verify(handler, times(1)).addError(contains(("Could not create a shutdown hook of type [" + incompatible) + "]"), any(IncompatibleClassException.class));
//         assertTrue(handler.inError, "Handler must be in error state");
//         verify(mockMic, never()).pushObject(any());
//     }

//     @Test
//     void handle_importReturnsNull_throwsNullPointerException() {
//         // GIVEN
//         String alias = "MyMissingHook";
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(alias);
//         // simulate missing import
//         when(mockMic.getImport(alias)).thenReturn(null);
//         ShutdownHookModelHandler handler = spyHandler();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.handle(mockMic, model), "Expected NPE because className becomes null before equals check");
//         // No further logging should have happened after the NPE point
//         verify(handler, never()).addInfo(anyString());
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addError(anyString());
//         assertFalse(handler.inError, "Error flag should remain false after NPE");
//         verify(mockMic, never()).pushObject(any());
//     }

//     @Test
//     void handle_classCastException_propagates() {
//         // GIVEN
//         String className = "com.example.WrongHook";
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ShutdownHookModelHandler handler = spyHandler();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             // Return a plain Object that does NOT extend ShutdownHookBase
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(new Object());
//             // WHEN / THEN
//             assertThrows(ClassCastException.class, () -> handler.handle(mockMic, model), "Expected ClassCastException because the instantiated object cannot be cast to ShutdownHookBase");
//         }
//         // No error flag change – the exception escaped before the catch block.
//         assertFalse(handler.inError, "Error flag should stay false when ClassCastException propagates");
//         verify(handler, never()).addError(anyString(), any());
//         verify(mockMic, never()).pushObject(any());
//     }

//     @Test
//     void handle_unexpectedRuntimeException_propagates() {
//         // GIVEN
//         String className = "com.example.BadHook";
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ShutdownHookModelHandler handler = spyHandler();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(ShutdownHookBase.class), eq(mockContext))).thenThrow(new IllegalStateException("boom"));
//             // WHEN / THEN
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mockMic, model), "Unexpected RuntimeException should propagate");
//             assertEquals("boom", ex.getMessage());
//         }
//         // No error flag set because the exception bypasses the catch block.
//         assertFalse(handler.inError, "Error flag should stay false when RuntimeException propagates");
//         verify(handler, never()).addError(anyString(), any());
//         verify(mockMic, never()).pushObject(any());
//     }
}