package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ShutdownHookModelHandler#handle(ModelInterpretationContext, Model)}.
 */
@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_handle_Test {

    private static Context context;

    private ShutdownHookModelHandler handler;

    @BeforeAll
    static void setupBeforeAll() {
        // a simple mock of Context is enough for the tests
        context = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // spy so that we can verify calls to addInfo / addWarn / addError
        handler = spy(new ShutdownHookModelHandler(context));
    }

    private static Stream<Arguments> defaultClassNameProvider() {
        return Stream.of(
                Arguments.of((String) null),
                Arguments.of(""),
                Arguments.of("   ")
        );
    }

    private static String buildMessage(Class<?> expected, Class<?> actual) {
        return "Incompatible class: expected [" + expected.getName() + "] but found [" + actual.getName() + "]";
    }

    @Test
    void handle_WithNullClassName_UsesDefaultAndPushesHook() {
        // arrange
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(null);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(null)).thenReturn(true);
            opt.when(() -> OptionHelper.instantiateByClassName(
                    ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME,
                    ShutdownHookBase.class,
                    context)).thenReturn(mock(ShutdownHookBase.class));

            // act
            handler.handle(mic, model);
        }

        // assert
        verify(mic).pushObject(any(ShutdownHookBase.class));
    }

    @Test
    void handle_WithOldClassName_RenamesAndEmitsWarnings() {
        // arrange
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        when(mic.getImport(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME))
                .thenReturn(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        ShutdownHookBase hookMock = mock(ShutdownHookBase.class);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME))
                    .thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(
                    ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME,
                    ShutdownHookBase.class,
                    context)).thenReturn(hookMock);

            // act
            handler.handle(mic, model);
        }

        // assert
        verify(handler).addWarn(ShutdownHookModelHandler.RENAME_WARNING);
        verify(handler).addWarn("Please use the new class name");
        verify(mic).pushObject(hookMock);
        verify(hookMock).setContext(context);
    }

    @Test
    void handle_WhenInstantiationFails_SetsInErrorAndLogsError() {
        // arrange
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn("some.invalid.Class");
        when(mic.getImport("some.invalid.Class")).thenReturn("some.invalid.Class");

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces("some.invalid.Class"))
                    .thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(
                    "some.invalid.Class",
                    ShutdownHookBase.class,
                    context)).thenThrow(new DynamicClassLoadingException("some.invalid.Class", new Exception("cannot load")));

            // act
            handler.handle(mic, model);
        }

        // assert
        assertTrue(handler.inError, "handler should be in error state");
        verify(handler).addError(startsWith("Could not create a shutdown hook of type [some.invalid.Class]"),
                any(Exception.class));
        verify(mic, never()).pushObject(any());
    }

    @ParameterizedTest
    @MethodSource("defaultClassNameProvider")
    void handle_WithDefaultClassName_UsesDefaultAndPushesHook(String suppliedClassName) {
        // arrange
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(suppliedClassName);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(suppliedClassName))
                    .thenReturn(suppliedClassName == null || suppliedClassName.trim().isEmpty());

            ShutdownHookBase defaultHook = mock(ShutdownHookBase.class);
            opt.when(() -> OptionHelper.instantiateByClassName(
                    ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME,
                    ShutdownHookBase.class,
                    context)).thenReturn(defaultHook);

            // act
            handler.handle(mic, model);
        }

        // assert
        verify(mic).pushObject(any(ShutdownHookBase.class));
        verify(handler, never()).addError(anyString(), any());
        assertFalse(handler.inError, "handler should not be in error state");
    }

    @Test
    void handle_WithExplicitDefaultClassName_InstantiatesWithoutRename() {
        // arrange
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME);
        when(mic.getImport(ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME))
                .thenReturn(ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME);
        ShutdownHookBase hook = mock(ShutdownHookBase.class);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME))
                    .thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(
                    ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME,
                    ShutdownHookBase.class,
                    context)).thenReturn(hook);

            // act
            handler.handle(mic, model);
        }

        // assert
        verify(handler, never()).addWarn(anyString());
        verify(mic).pushObject(hook);
        verify(hook).setContext(context);
        assertFalse(handler.inError);
    }

    @Test
    void handle_WithCustomClassName_ImportedAndInstantiated() {
        // arrange
        String customClass = "my.pkg.MyHook";
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(customClass);
        when(mic.getImport(customClass)).thenReturn(customClass);
        ShutdownHookBase customHook = mock(ShutdownHookBase.class);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(customClass)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(customClass, ShutdownHookBase.class, context))
                    .thenReturn(customHook);

            // act
            handler.handle(mic, model);
        }

        // assert
        verify(mic).pushObject(customHook);
        verify(customHook).setContext(context);
        verify(handler, never()).addWarn(anyString());
        verify(handler, never()).addError(anyString(), any());
        assertFalse(handler.inError);
    }

    @Test
    void handle_WithImportAlias_ResolvesAndInstantiates() {
        // arrange
        String alias = "MyHook";
        String fqcn = "my.pkg.MyHook";
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(alias);
        when(mic.getImport(alias)).thenReturn(fqcn);
        ShutdownHookBase hook = mock(ShutdownHookBase.class);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(alias)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(fqcn, ShutdownHookBase.class, context))
                    .thenReturn(hook);

            // act
            handler.handle(mic, model);
        }

        // assert
        verify(mic).pushObject(hook);
        verify(hook).setContext(context);
        verify(handler, never()).addWarn(anyString());
        assertFalse(handler.inError);
    }

    @Test
    void handle_OldClassName_ImportedToDefault_NoRenameWarnings() {
        // arrange
        String oldName = ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME;
        String newName = ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME;
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(oldName);
        when(mic.getImport(oldName)).thenReturn(newName);
        ShutdownHookBase hook = mock(ShutdownHookBase.class);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(oldName)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(newName, ShutdownHookBase.class, context))
                    .thenReturn(hook);

            // act
            handler.handle(mic, model);
        }

        // assert
        verify(handler, never()).addWarn(anyString());
        verify(mic).pushObject(hook);
        verify(hook).setContext(context);
        assertFalse(handler.inError);
    }

//     @Test
//     void handle_IncompatibleClassException_LogsErrorAndSetsInError() {
//         // arrange
//         String badClass = "my.pkg.NotAShutdownHook";
//         ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
//         ShutdownHookModel model = mock(ShutdownHookModel.class);
//         when(model.getClassName()).thenReturn(badClass);
//         when(mic.getImport(badClass)).thenReturn(badClass);
// 
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(badClass)).thenReturn(false);
//             opt.when(() -> OptionHelper.instantiateByClassName(badClass, ShutdownHookBase.class, context))
//                     .thenThrow(new IncompatibleClassException(Object.class, String.class));
// 
//             // act
//             handler.handle(mic, model);
//         }
// 
//         // assert
//         assertTrue(handler.inError, "handler should be in error state");
//         verify(handler).addError(startsWith("Could not create a shutdown hook of type [" + badClass + "]"),
//                 any(IncompatibleClassException.class));
//         verify(mic, never()).pushObject(any());
//     }

    @Test
    void handle_DynamicClassLoadingException_LogsErrorAndSetsInError() {
        // arrange
        String missingClass = "non.existent.Class";
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(missingClass);
        when(mic.getImport(missingClass)).thenReturn(missingClass);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(missingClass)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(missingClass, ShutdownHookBase.class, context))
                    .thenThrow(new DynamicClassLoadingException(missingClass, new Exception("cannot load")));

            // act
            handler.handle(mic, model);
        }

        // assert
        assertTrue(handler.inError);
        verify(handler).addError(startsWith("Could not create a shutdown hook of type [" + missingClass + "]"),
                any(DynamicClassLoadingException.class));
        verify(mic, never()).pushObject(any());
    }

    @Test
    void handle_ClassNameWithWhitespace_LeadsToLoadingFailure() {
        // arrange
        String spacedName = "  my.pkg.MyHook  ";
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(spacedName);
        when(mic.getImport(spacedName)).thenReturn(spacedName);

        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(spacedName)).thenReturn(false);
            opt.when(() -> OptionHelper.instantiateByClassName(spacedName, ShutdownHookBase.class, context))
                    .thenThrow(new DynamicClassLoadingException(spacedName, new Exception("class not found")));

            // act
            handler.handle(mic, model);
        }

        // assert
        assertTrue(handler.inError);
        verify(handler).addError(startsWith("Could not create a shutdown hook of type [" + spacedName + "]"),
                any(DynamicClassLoadingException.class));
        verify(mic, never()).pushObject(any());
    }

    @Test
    void handle_NullImportResult_ThrowsNullPointerException() {
        // arrange
        String someHook = "SomeHook";
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
        ShutdownHookModel model = mock(ShutdownHookModel.class);
        when(model.getClassName()).thenReturn(someHook);
        when(mic.getImport(someHook)).thenReturn(null);

        // act & assert
        assertThrows(NullPointerException.class,
                () -> handler.handle(mic, model),
                "Expected NPE when import returns null");
        assertFalse(handler.inError);
    }
}