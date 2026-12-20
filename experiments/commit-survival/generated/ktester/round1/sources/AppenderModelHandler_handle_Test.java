package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import ch.qos.logback.core.model.processor.ModelHandlerException;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_handle_Test {

    /**
     * shared mock that can be reused for all tests
     */
    @Mock
    Context context;

    /**
     * the handler under test – created per test so that state does not leak
     */
    AppenderModelHandler<Object> handler;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh handler for every test case
        handler = new AppenderModelHandler<>(context);
    }

    /**
     * Retrieves a private boolean field from the handler via reflection.
     */
    private static boolean getPrivateBoolean(AppenderModelHandler<?> h, String fieldName) throws Exception {
        Field f = AppenderModelHandler.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (boolean) f.get(h);
    }

    /**
     * Happy‑path: the appender name is referenced, the class can be instantiated and the
     * appender is pushed onto the {@link ModelInterpretationContext} stack.
     */
    @Test
    void handle_appenderReferenced_successfulInstantiation() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "myAppender";
        String originalClassName = "my.pkg.MyAppender";
        String importedClassName = "my.pkg.MyAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(originalClassName)).thenReturn(importedClassName);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(originalClassName);
        @SuppressWarnings("unchecked")
        Appender<Object> appenderMock = mock(Appender.class);
        try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
            mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(importedClassName, Appender.class, context)).thenReturn(appenderMock);
            handler.handle(mic, model);
            verify(mic).pushObject(appenderMock);
            verify(appenderMock).setContext(context);
            verify(appenderMock).setName(appenderName);
            verify(model, never()).markAsSkipped();
        }
    }

    /**
     * When the appender name is not referenced by any dependent component the handler
     * must skip processing and mark the model as skipped.
     */
    @Test
    void handle_appenderNotReferenced_skipsProcessing() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "unusedAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(false);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        handler.handle(mic, model);
        verify(model).markAsSkipped();
        verifyNoMoreInteractions(mic);
    }

    /**
     * If the underlying instantiation fails, the handler must wrap the exception in a
     * {@link ModelHandlerException} and set the internal error flag (the flag is not
     * observable, but we can assert that the exception is thrown and that the MIC stack
     * was not modified).
     */
    @Test
    void handle_instantiationFails_throwsModelHandlerException() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "badAppender";
        String originalClassName = "bad.pkg.BadAppender";
        String importedClassName = "bad.pkg.BadAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(originalClassName)).thenReturn(importedClassName);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(originalClassName);
        RuntimeException cause = new RuntimeException("instantiation failure");
        try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
            mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(importedClassName, Appender.class, context)).thenThrow(cause);
            ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
            assertSame(cause, thrown.getCause(), "The original cause should be wrapped inside ModelHandlerException");
            verify(mic, never()).pushObject(any());
        }
    }

    @Test
    void handle_successfulInstantiationWithImportAlias() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "myAppender";
        String aliasClassName = "MyAppenderAlias";
        String realClassName = "com.example.RealAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(aliasClassName)).thenReturn(realClassName);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(aliasClassName);
        @SuppressWarnings("unchecked")
        Appender<Object> appenderMock = mock(Appender.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(realClassName, Appender.class, context)).thenReturn(appenderMock);
            handler.handle(mic, model);
            verify(mic).pushObject(appenderMock);
            verify(appenderMock).setContext(context);
            verify(appenderMock).setName(appenderName);
            verify(model, never()).markAsSkipped();
            assertFalse(getPrivateBoolean(handler, "skipped"));
            assertFalse(getPrivateBoolean(handler, "inError"));
        }
    }

    @Test
    void handle_appenderNameSubstitutionIsApplied() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String placeholder = "${appName}";
        String substituted = "dynamicAppender";
        String className = "com.example.DynamicAppender";
        when(mic.subst(placeholder)).thenReturn(substituted);
        when(mic.hasDependers(substituted)).thenReturn(true);
        when(mic.getImport(className)).thenReturn(className);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(placeholder);
        when(model.getClassName()).thenReturn(className);
        @SuppressWarnings("unchecked")
        Appender<Object> appenderMock = mock(Appender.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(className, Appender.class, context)).thenReturn(appenderMock);
            handler.handle(mic, model);
            verify(mic).pushObject(appenderMock);
            verify(appenderMock).setContext(context);
            verify(appenderMock).setName(substituted);
            verify(model, never()).markAsSkipped();
            assertFalse(getPrivateBoolean(handler, "skipped"));
            assertFalse(getPrivateBoolean(handler, "inError"));
        }
    }

    @Test
    void handle_nonAppenderClassInstantiation_throwsModelHandlerException() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "badAppender";
        String className = "java.lang.String";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(className)).thenReturn(className);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(className);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(className, Appender.class, context)).thenReturn("I am not an Appender");
            ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
            assertTrue(thrown.getCause() instanceof ClassCastException);
            assertTrue(getPrivateBoolean(handler, "inError"));
            verify(mic, never()).pushObject(any());
        }
    }

    @Test
    void handle_nullClassName_throwsModelHandlerException() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "nullClassAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(null)).thenReturn(null);
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(null);
        IllegalArgumentException cause = new IllegalArgumentException("class name is null");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(null, Appender.class, context)).thenThrow(cause);
            ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
            assertSame(cause, thrown.getCause());
            assertTrue(getPrivateBoolean(handler, "inError"));
            verify(mic, never()).pushObject(any());
        }
    }

    @Test
    void handle_pushObjectThrows_throwsModelHandlerException() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "pushFailAppender";
        String className = "com.example.GoodAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(className)).thenReturn(className);
        doThrow(new RuntimeException("push failed")).when(mic).pushObject(any());
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(className);
        @SuppressWarnings("unchecked")
        Appender<Object> appenderMock = mock(Appender.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(className, Appender.class, context)).thenReturn(appenderMock);
            ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
            assertTrue(thrown.getCause() instanceof RuntimeException);
            assertEquals("push failed", thrown.getCause().getMessage());
            assertTrue(getPrivateBoolean(handler, "inError"));
        }
    }

    @Test
    void handle_importResolutionThrows_propagatesException() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "importFailAppender";
        String className = "com.example.UnknownAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(className)).thenThrow(new ClassNotFoundException("class not found"));
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(className);
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
        assertTrue(thrown.getCause() instanceof ClassNotFoundException);
        assertEquals("class not found", thrown.getCause().getMessage());
        // flags should stay at default values because the method never entered the try‑block
        assertFalse(getPrivateBoolean(handler, "skipped"));
        assertFalse(getPrivateBoolean(handler, "inError"));
    }

    @Test
    void handle_nameSubstitutionThrows_propagatesException() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String placeholder = "${badName}";
        when(mic.subst(placeholder)).thenThrow(new IllegalArgumentException("bad substitution"));
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(placeholder);
        when(model.getClassName()).thenReturn("com.example.AnyAppender");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, model));
        assertEquals("bad substitution", thrown.getMessage());
        assertFalse(getPrivateBoolean(handler, "skipped"));
        assertFalse(getPrivateBoolean(handler, "inError"));
    }

    @Test
    void handle_dependerCheckThrows_propagatesException() throws Exception {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String appenderName = "anyAppender";
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenThrow(new NullPointerException("null dependers"));
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn("com.example.AnyAppender");
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> handler.handle(mic, model));
        assertEquals("null dependers", thrown.getMessage());
        assertFalse(getPrivateBoolean(handler, "skipped"));
        assertFalse(getPrivateBoolean(handler, "inError"));
    }
}