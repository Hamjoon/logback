package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Appender;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_handle_Test {

    @Mock
    Context context;

    @Mock
    ModelInterpretationContext mic;

    @Mock
    AppenderModel appenderModel;

    // not used directly – the handler casts to AppenderModel
    @Mock
    Model genericModel;

    // dummy appender returned by OptionHelper
    @Mock
    Appender<Object> appender;

    AppenderModelHandler<Object> handler;

    @BeforeEach
    void setupBeforeEach() {
        handler = new AppenderModelHandler<>(context);
        // The constructor of AppenderModelHandler takes a Context (inherited from ModelHandlerBase)
        handler = new AppenderModelHandler<>(context);
    }

    /* --------------------------------------------------------------------- */
    private static boolean getBooleanField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(target);
    }

    /**
     * Scenario 1 – the appender name is not referenced anywhere.
     * The handler must mark the model as skipped and return without touching the MIC.
     */
    @Test
    void handle_whenAppenderNotReferenced_thenSkipProcessing() throws Exception {
        // given
        when(appenderModel.getName()).thenReturn("myAppender");
        when(mic.subst("myAppender")).thenReturn("myAppender");
        when(mic.hasDependers("myAppender")).thenReturn(false);
        // when
        handler.handle(mic, appenderModel);
        // then
        verify(appenderModel).markAsSkipped();
        verify(mic, never()).pushObject(any());
        assertTrue(getBooleanField(handler, "skipped"), "The internal 'skipped' flag must be true after skipping");
        assertFalse(getBooleanField(handler, "inError"), "The internal 'inError' flag must remain false when skipping");
    }

    /**
     * Scenario 2 – normal processing path.
     * The handler should instantiate the appender, set its context & name,
     * and push it onto the MIC object stack.
     */
    @Test
    void handle_whenAppenderCanBeInstantiated_thenPushesAppender() throws Exception {
        // given
        String appenderName = "myAppender";
        String originalClassName = "com.example.DummyAppender";
        // no import mapping for this test
        String importedClassName = originalClassName;
        when(appenderModel.getName()).thenReturn(appenderName);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(appenderModel.getClassName()).thenReturn(originalClassName);
        when(mic.getImport(originalClassName)).thenReturn(importedClassName);
        // mock static OptionHelper.instantiateByClassName(...)
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(importedClassName), eq(Appender.class), eq(context))).thenReturn(appender);
            // when
            handler.handle(mic, appenderModel);
            // then
            InOrder inOrder = inOrder(appender, mic);
            inOrder.verify(appender).setContext(context);
            inOrder.verify(appender).setName(appenderName);
            inOrder.verify(mic).pushObject(appender);
        }
    }

    /**
     * Scenario 3 – instantiation fails.
     * The handler must set the internal error flag, log the error and re‑throw a ModelHandlerException.
     */
    @Test
    void handle_whenInstantiationFails_thenThrowsModelHandlerException() throws Exception {
        // given
        String appenderName = "badAppender";
        String className = "com.example.FailingAppender";
        when(appenderModel.getName()).thenReturn(appenderName);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(appenderModel.getClassName()).thenReturn(className);
        when(mic.getImport(className)).thenReturn(className);
        RuntimeException cause = new RuntimeException("instantiation error");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(Appender.class), eq(context))).thenThrow(cause);
            // when / then
            ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, appenderModel));
            assertSame(cause, ex.getCause(), "The cause of ModelHandlerException should be the original instantiation exception");
            assertTrue(getBooleanField(handler, "inError"));
            assertFalse(getBooleanField(handler, "skipped"));
            verify(mic, never()).pushObject(any());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handle_whenImportReturnsNull_thenThrowsModelHandlerException() throws Exception {
        // given
        String appenderName = "nullClassAppender";
        String originalClass = "com.example.NullClassAppender";
        when(appenderModel.getName()).thenReturn(appenderName);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(appenderModel.getClassName()).thenReturn(originalClass);
        // simulate missing import
        when(mic.getImport(originalClass)).thenReturn(null);
        // OptionHelper will be called with a null className – we force it to throw NPE
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(isNull(), eq(Appender.class), eq(context))).thenThrow(new NullPointerException("className is null"));
            ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, appenderModel));
            assertTrue(ex.getCause() instanceof NullPointerException);
            assertTrue(getBooleanField(handler, "inError"));
            verify(mic, never()).pushObject(any());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handle_whenInstantiatedObjectIsNotAppender_thenThrowsModelHandlerException() throws Exception {
        // given
        String appenderName = "wrongTypeAppender";
        String className = "com.example.WrongTypeAppender";
        when(appenderModel.getName()).thenReturn(appenderName);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(appenderModel.getClassName()).thenReturn(className);
        when(mic.getImport(className)).thenReturn(className);
        // any object that does NOT implement Appender
        Object notAnAppender = new Object();
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(Appender.class), eq(context))).thenReturn(notAnAppender);
            ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, appenderModel));
            assertTrue(ex.getCause() instanceof ClassCastException);
            assertTrue(getBooleanField(handler, "inError"));
            verify(mic, never()).pushObject(any());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handle_successfulProcessing_doesNotMarkModelSkipped() throws Exception {
        // given
        String appenderName = "goodAppender";
        String className = "com.example.GoodAppender";
        when(appenderModel.getName()).thenReturn(appenderName);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(appenderModel.getClassName()).thenReturn(className);
        when(mic.getImport(className)).thenReturn(className);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(Appender.class), eq(context))).thenReturn(appender);
            handler.handle(mic, appenderModel);
            // verify normal flow
            verify(appenderModel, never()).markAsSkipped();
            verify(appender).setContext(context);
            verify(appender).setName(appenderName);
            verify(mic).pushObject(appender);
            // internal flags
            assertFalse(getBooleanField(handler, "skipped"));
            assertFalse(getBooleanField(handler, "inError"));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handle_whenAppenderNameIsEmpty_thenProcessesNormally() throws Exception {
        // given
        String emptyName = "";
        String className = "com.example.EmptyNameAppender";
        when(appenderModel.getName()).thenReturn(emptyName);
        when(mic.subst(emptyName)).thenReturn(emptyName);
        // empty key present
        when(mic.hasDependers(emptyName)).thenReturn(true);
        when(appenderModel.getClassName()).thenReturn(className);
        when(mic.getImport(className)).thenReturn(className);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(Appender.class), eq(context))).thenReturn(appender);
            handler.handle(mic, appenderModel);
            // verify that empty name is still set on the appender
            verify(appender).setName(emptyName);
            verify(appender).setContext(context);
            verify(mic).pushObject(appender);
            assertFalse(getBooleanField(handler, "skipped"));
            assertFalse(getBooleanField(handler, "inError"));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handle_whenAppenderSetContextThrows_thenThrowsModelHandlerException() throws Exception {
        // given
        String appenderName = "badContextAppender";
        String className = "com.example.BadContextAppender";
        when(appenderModel.getName()).thenReturn(appenderName);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(appenderModel.getClassName()).thenReturn(className);
        when(mic.getImport(className)).thenReturn(className);
        // mock OptionHelper to return our appender mock
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(Appender.class), eq(context))).thenReturn(appender);
            // make setContext throw
            doThrow(new IllegalStateException("bad context")).when(appender).setContext(context);
            ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, appenderModel));
            assertTrue(ex.getCause() instanceof IllegalStateException);
            assertTrue(getBooleanField(handler, "inError"));
            // pushObject must never be called because the exception occurs before the push
            verify(mic, never()).pushObject(any());
        }
    }
}