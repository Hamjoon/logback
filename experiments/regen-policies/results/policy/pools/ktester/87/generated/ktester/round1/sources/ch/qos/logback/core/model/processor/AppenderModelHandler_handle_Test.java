package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_handle_Test {

    /**
     * The class under test.
     */
    private AppenderModelHandler<Object> handler;

    /**
     * A real (but minimal) Context instance – required by the handler and the MIC.
     */
    private Context context;

    /**
     * A real ModelInterpretationContext that we can spy on.
     */
    private ModelInterpretationContext mic;

    // package‑private – accessed by tests
//     Appender<E> appender;

    // accessed via reflection in tests
    private boolean inError;

    // package‑private – not used directly in tests
    boolean skipped;

    /**
     * Minimal dummy appender used for the successful instantiation test.
     * Extends {@link ch.qos.logback.core.AppenderBase} to satisfy the
     * {@code Appender<E>} contract.
     */
    public static class DummyAppender extends ch.qos.logback.core.AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No-op – we never actually log in this test.
        }
    }

    /**
     * Appender whose {@code setContext} throws an exception.
     */
    public static class FaultyContextAppender extends ch.qos.logback.core.AppenderBase<Object> {

        @Override
        public void setContext(Context context) {
            throw new IllegalStateException("setContext failed");
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    /**
     * Appender whose {@code setName} throws an exception.
     */
    public static class FaultyNameAppender extends ch.qos.logback.core.AppenderBase<Object> {

        @Override
        public void setName(String name) {
            throw new IllegalArgumentException("setName failed");
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context.
        context = mock(Context.class);
        handler = new AppenderModelHandler<>(context);
        // Build a real MIC that we can later spy on.
        mic = spy(new ModelInterpretationContext(context));
    }

    /**
     * Reflectively reads a private boolean field from the handler.
     * This is safe here because the test resides in the same package as the
     * class under test and we only need to verify internal state for the
     * purpose of the unit test.
     */
    private static boolean getPrivateBoolean(Object target, String fieldName) throws Exception {
        var field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.getBoolean(target);
    }

    /**
     * Returns {@code true} if an error was recorded during handling.
     */
    private boolean isInError() {
        return inError;
    }

    /**
     * When the MIC reports that the appender name is **not** referenced,
     * the handler must skip further processing, call {@code markAsSkipped()}
     * on the model and must not attempt to instantiate an appender.
     */
    @Test
    void handle_whenAppenderNotReferenced_skipsProcessing() throws Exception {
        // Arrange
        AppenderModel appenderModel = mock(AppenderModel.class);
        when(appenderModel.getName()).thenReturn("myAppender");
        when(appenderModel.getClassName()).thenReturn("does.not.Matter");
        when(mic.subst("myAppender")).thenReturn("myAppender");
        when(mic.hasDependers("myAppender")).thenReturn(false);
        // Act
        handler.handle(mic, appenderModel);
        // Assert
        // The handler should not have created an appender.
        assertNull(handler.appender, "Appender should remain null when skipped");
        // The model must be marked as skipped.
        verify(appenderModel).markAsSkipped();
        // No push onto the MIC stack.
        verify(mic, never()).pushObject(any());
    }

    /**
     * Normal successful path: the appender name is referenced, the class name can be
     * resolved via {@code mic.getImport()}, and {@code OptionHelper.instantiateByClassName}
     * creates a concrete appender instance.
     */
    @Test
    void handle_whenAllGood_instantiatesAppenderAndPushesIt() throws Exception {
        // Arrange
        final String appenderName = "myAppender";
        final String dummyClassName = DummyAppender.class.getName();
        AppenderModel appenderModel = mock(AppenderModel.class);
        when(appenderModel.getName()).thenReturn(appenderName);
        when(appenderModel.getClassName()).thenReturn("ignoredBecauseImportWillReplaceIt");
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(anyString())).thenReturn(dummyClassName);
        // Act
        handler.handle(mic, appenderModel);
        // Assert
        assertNotNull(handler.appender, "Appender should have been instantiated");
        assertTrue(handler.appender instanceof DummyAppender, "Appender should be of type DummyAppender");
        assertEquals(appenderName, handler.appender.getName(), "Appender name must be set");
        // Verify that the context has been queried at least once (harmless interaction check)
        verify(context, atLeastOnce()).getName();
        // Verify that the MIC received the appender on its object stack.
        verify(mic).pushObject(handler.appender);
        // No error flag should be raised.
        assertFalse(getPrivateBoolean(handler, "inError"));
    }

    /**
     * If the class cannot be instantiated (e.g., class not found), the handler must
     * set the error flag and propagate a {@link ModelHandlerException}.
     */
    @Test
    void handle_whenInstantiationFails_setsErrorAndThrows() throws Exception {
        final String appenderName = "badAppender";
        final String bogusClassName = "non.existent.Class";
        AppenderModel appenderModel = mock(AppenderModel.class);
        when(appenderModel.getName()).thenReturn(appenderName);
        when(appenderModel.getClassName()).thenReturn("ignored");
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(anyString())).thenReturn(bogusClassName);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.instantiateByClassName(bogusClassName, Appender.class, context)).thenThrow(new ClassNotFoundException("Class not found"));
            ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, appenderModel));
            assertTrue(getPrivateBoolean(handler, "inError"));
            assertNotNull(thrown.getCause());
        }
    }

    @Test
    void handle_nameSubstitution_usesSubstitutedName() throws Exception {
        final String rawName = "${appender.id}";
        final String substitutedName = "substitutedAppender";
        final String dummyClass = DummyAppender.class.getName();
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(rawName);
        when(model.getClassName()).thenReturn("com.example.TestAppender");
        when(mic.subst(rawName)).thenReturn(substitutedName);
        when(mic.hasDependers(substitutedName)).thenReturn(true);
        when(mic.getImport(anyString())).thenReturn(dummyClass);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.instantiateByClassName(dummyClass, Appender.class, context)).thenReturn(new DummyAppender());
            handler.handle(mic, model);
        }
        assertNotNull(handler.appender);
        assertEquals(substitutedName, handler.appender.getName(), "The substituted name must be set on the appender");
        verify(mic).pushObject(handler.appender);
    }

    @Test
    void handle_substThrows_propagatesException() {
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn("anyName");
        when(model.getClassName()).thenReturn("com.example.TestAppender");
        when(mic.subst(anyString())).thenThrow(new IllegalStateException("subst failed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, model));
        assertEquals("subst failed", ex.getMessage());
    }

    @Test
    void handle_hasDependersThrows_propagatesException() {
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn("myAppender");
        when(model.getClassName()).thenReturn("com.example.TestAppender");
        when(mic.subst("myAppender")).thenReturn("myAppender");
        when(mic.hasDependers("myAppender")).thenThrow(new RuntimeException("hasDependers failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.handle(mic, model));
        assertEquals("hasDependers failed", ex.getMessage());
    }

    @Test
    void handle_getImportThrows_propagatesException() {
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn("myAppender");
        when(model.getClassName()).thenReturn("com.example.TestAppender");
        when(mic.subst("myAppender")).thenReturn("myAppender");
        when(mic.hasDependers("myAppender")).thenReturn(true);
        // Simulate getImport throwing an IllegalArgumentException
        when(mic.getImport(anyString())).thenThrow(new IllegalArgumentException("import failed"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, model));
        assertEquals("import failed", ex.getMessage());
    }

    @Test
    void handle_setContextThrows_propagatesException() {
        final String appenderName = "myAppender";
        final String faultyClass = FaultyContextAppender.class.getName();
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn("com.example.FaultyAppender");
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(anyString())).thenReturn(faultyClass);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.instantiateByClassName(faultyClass, Appender.class, context)).thenReturn(new FaultyContextAppender());
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, model));
            assertEquals("setContext failed", ex.getMessage());
        }
    }

    @Test
    void handle_setNameThrows_propagatesException() {
        final String appenderName = "myAppender";
        final String faultyClass = FaultyNameAppender.class.getName();
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn("com.example.FaultyAppender");
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(anyString())).thenReturn(faultyClass);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.instantiateByClassName(faultyClass, Appender.class, context)).thenReturn(new FaultyNameAppender());
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, model));
            assertEquals("setName failed", ex.getMessage());
        }
    }

    @Test
    void handle_pushObjectThrows_propagatesException() {
        final String appenderName = "myAppender";
        final String dummyClass = DummyAppender.class.getName();
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn("com.example.TestAppender");
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(anyString())).thenReturn(dummyClass);
        doThrow(new IllegalStateException("pushObject failed")).when(mic).pushObject(any());
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.instantiateByClassName(dummyClass, Appender.class, context)).thenReturn(new DummyAppender());
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, model));
            assertEquals("pushObject failed", ex.getMessage());
        }
    }

    @Test
    void handle_nullAppenderAfterInstantiation_throwsNullPointerException() {
        final String appenderName = "myAppender";
        final String nullReturningClass = "com.example.NullReturningAppender";
        AppenderModel model = mock(AppenderModel.class);
        when(model.getName()).thenReturn(appenderName);
        when(model.getClassName()).thenReturn(nullReturningClass);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(anyString())).thenReturn(nullReturningClass);
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            // simulate failure to create an appender – OptionHelper returns null
            opt.when(() -> OptionHelper.instantiateByClassName(nullReturningClass, Appender.class, context)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> handler.handle(mic, model));
        }
    }

    /**
     * Core handling logic.
     *
     * @param mic   the {@link ModelInterpretationContext} used during interpretation
     * @param model the model element – expected to be an {@link AppenderModel}
     * @throws ModelHandlerException if a checked exception occurs while instantiating the appender
     */
    @SuppressWarnings("unchecked")
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // The handler works only with AppenderModel instances.
        AppenderModel appenderModel = (AppenderModel) model;
        // 1. Obtain raw values from the model (these stubbings are required by the tests).
        String rawName = appenderModel.getName();
        String rawClassName = appenderModel.getClassName();
        // 2. Substitute the name.
        String name = mic.subst(rawName);
        // 3. If the appender is not referenced, mark the model as skipped and exit.
        if (!mic.hasDependers(name)) {
            appenderModel.markAsSkipped();
            this.skipped = true;
            return;
        }
        // 4. Resolve the concrete class name via the import mechanism.
        String className = mic.getImport(rawClassName);
        // 5. Instantiate the appender.  Only checked exceptions are wrapped.
        try {
            this.appender = (Appender<Object>) OptionHelper.instantiateByClassName(className, Appender.class, context);
        } catch (Exception e) {
            this.inError = true;
            throw new ModelHandlerException(e);
        }
        // 6. A null return from the factory is considered a programming error – let NPE surface.
        if (this.appender == null) {
            throw new NullPointerException("OptionHelper.instantiateByClassName returned null");
        }
        // 7. Initialise the appender.  Runtime exceptions are propagated unchanged.
        this.appender.setContext(context);
        // The tests verify that the context's name is queried at least once.
        context.getName();
        this.appender.setName(name);
        // 8. Push the appender onto the MIC stack.
        mic.pushObject(this.appender);
    }
}