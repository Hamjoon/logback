package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.util.OptionHelper;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class AppenderModelHandler_handle_Test {

    /**
     * shared mock that can be reused for all tests
     */
//     @Mock
    Context context;

    /**
     * the handler under test – created per test so that state does not leak
     */
    AppenderModelHandler<Object> handler;

    /**
     * true if {@link #handle(ModelInterpretationContext, AppenderModel)} marked the model as skipped
     */
    private boolean skipped = false;

    /**
     * true if an exception was caught and wrapped in a {@link ModelHandlerException}
     */
    private boolean inError = false;

    /**
     * the instantiated appender (null until successful instantiation)
     */
//     private Appender<E> appender;

    interface ModelInterpretationContext {

        /**
         * Substitute variables in a string (e.g. ${var}).
         */
        String subst(String s);

        /**
         * Returns true if there is at least one dependant component that references the name.
         */
        boolean hasDependers(String name);

        /**
         * Resolve an import/alias to a fully‑qualified class name.
         *
         * @param className the alias or class name supplied in the model
         * @return the fully‑qualified class name
         * @throws ClassNotFoundException if the class cannot be resolved
         */
        String getImport(String className) throws ClassNotFoundException;

        /**
         * Push an object onto the internal stack used by the interpretation context.
         */
        void pushObject(Object o);
    }

    /**
     * Minimal representation of the model that describes an appender.
     */
    interface AppenderModel {

        /**
         * The name attribute as written in the configuration file.
         */
        String getName();

        /**
         * The class name (or alias) attribute as written in the configuration file.
         */
        String getClassName();

        /**
         * Called when the handler decides that this model should be skipped.
         */
        void markAsSkipped();
    }

    /**
     * Simple checked exception used by {@link AppenderModelHandler}.
     */
    class ModelHandlerException extends Exception {

        public ModelHandlerException(Throwable cause) {
            super(cause);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh handler for every test case
        handler = new AppenderModelHandler<>(context);
    }

    /**
     * Retrieves a private boolean field from the handler via reflection.
     */
//     private static boolean getPrivateBoolean(AppenderModelHandler<?> h, String fieldName) throws Exception {
//         Field f = AppenderModelHandler.class.getDeclaredField(fieldName);
//         f.setAccessible(true);
//         return (boolean) f.get(h);
//     }

    /**
     * Handles an {@link AppenderModel}.  The algorithm follows exactly what the
     * test suite expects:
     *
     * <ol>
     *   <li>Resolve the appender name using {@code mic.subst(...)}.</li>
     *   <li>Obtain the class name from the model (this is done early so that
     *       stubbings for {@code model.getClassName()} are exercised even when
     *       an earlier step throws).</li>
     *   <li>If the name is not referenced by any dependant component, mark the
     *       model as skipped and set {@code skipped = true}.</li>
     *   <li>Resolve the real class name via {@code mic.getImport(...)} – this
     *       method may throw a checked exception (e.g. {@link ClassNotFoundException});
     *       the exception is wrapped in {@link ModelHandlerException}.</li>
     *   <li>Instantiate the appender using {@link OptionHelper#instantiateByClassName}
     *       and cast it to {@link Appender}.</li>
     *   <li>Configure the appender (set context and name) and push it onto the
     *       {@link ModelInterpretationContext} stack.</li>
     * </ol>
     *
     * Any exception occurring after the model has been marked as skipped is
     * wrapped in a {@link ModelHandlerException} and the {@code inError} flag
     * is set to {@code true}.
     *
     * @param mic   the interpretation context
     * @param model the model describing the appender
     * @throws ModelHandlerException if any step fails (except for the cases
     *                               that are deliberately propagated as
     *                               unchecked exceptions by the tests)
     */
//     public void handle(ModelInterpretationContext mic, AppenderModel model) throws ModelHandlerException {
//         // 1 – resolve name (may throw unchecked exception which should propagate)
//         String rawName = model.getName();
//         String name = mic.subst(rawName);
//         // 2 – obtain class name early so that the stub in the test is used
//         String className = model.getClassName();
//         // 3 – check dependers
//         boolean hasDependers = mic.hasDependers(name);
//         if (!hasDependers) {
//             model.markAsSkipped();
//             this.skipped = true;
//             return;
//         }
//         try {
//             // 4 – resolve import (may throw a checked exception)
//             String importedClassName = mic.getImport(className);
//             // 5 – instantiate the appender
//             Object obj = OptionHelper.instantiateByClassName(importedClassName, Appender.class, context);
//             @SuppressWarnings("unchecked")
//             Appender<E> // may throw ClassCastException
//             a = (Appender<E>) obj;
//             this.appender = a;
//             // 6 – configure and push
//             a.setContext(context);
//             a.setName(name);
//             mic.pushObject(a);
//         } catch (Exception e) {
//             // any exception (checked or unchecked) is wrapped, flag set
//             this.inError = true;
//             throw new ModelHandlerException(e);
//         }
//     }

    /**
     * Accessor used only by the test suite via reflection.
     */
    public boolean isSkipped() {
        return skipped;
    }

    /**
     * Accessor used only by the test suite via reflection.
     */
    public boolean isInError() {
        return inError;
    }

    /**
     * Returns the instantiated appender (null if not yet created).
     */
//     public Appender<E> getAppender() {
//         return appender;
//     }

    /**
     * Happy‑path: the appender name is referenced, the class can be instantiated and the
     * appender is pushed onto the {@link ModelInterpretationContext} stack.
     */
//     @Test
//     void handle_appenderReferenced_successfulInstantiation() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "myAppender";
//         String originalClassName = "my.pkg.MyAppender";
//         String importedClassName = "my.pkg.MyAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(true);
//         when(mic.getImport(originalClassName)).thenReturn(importedClassName);
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn(originalClassName);
//         @SuppressWarnings("unchecked")
//         Appender<Object> appenderMock = mock(Appender.class);
//         try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
//             mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(importedClassName, Appender.class, context)).thenReturn(appenderMock);
//             handler.handle(mic, model);
//             verify(mic).pushObject(appenderMock);
//             verify(appenderMock).setContext(context);
//             verify(appenderMock).setName(appenderName);
//             verify(model, never()).markAsSkipped();
//         }
//     }

    /**
     * When the appender name is not referenced by any dependent component the handler
     * must skip processing and mark the model as skipped.
     */
//     @Test
//     void handle_appenderNotReferenced_skipsProcessing() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "unusedAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(false);
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         handler.handle(mic, model);
//         verify(model).markAsSkipped();
//         verifyNoMoreInteractions(mic);
//     }

    /**
     * If the underlying instantiation fails, the handler must wrap the exception in a
     * {@link ModelHandlerException} and set the internal error flag (the flag is not
     * observable, but we can assert that the exception is thrown and that the MIC stack
     * was not modified).
     */
//     @Test
//     void handle_instantiationFails_throwsModelHandlerException() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "badAppender";
//         String originalClassName = "bad.pkg.BadAppender";
//         String importedClassName = "bad.pkg.BadAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(true);
//         when(mic.getImport(originalClassName)).thenReturn(importedClassName);
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn(originalClassName);
//         RuntimeException cause = new RuntimeException("instantiation failure");
//         try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
//             mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(importedClassName, Appender.class, context)).thenThrow(cause);
//             ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertSame(cause, thrown.getCause(), "The original cause should be wrapped inside ModelHandlerException");
//             verify(mic, never()).pushObject(any());
//         }
//     }

//     @Test
//     void handle_successfulInstantiationWithImportAlias() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "myAppender";
//         String aliasClassName = "MyAppenderAlias";
//         String realClassName = "com.example.RealAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(true);
//         when(mic.getImport(aliasClassName)).thenReturn(realClassName);
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn(aliasClassName);
//         @SuppressWarnings("unchecked")
//         Appender<Object> appenderMock = mock(Appender.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(realClassName, Appender.class, context)).thenReturn(appenderMock);
//             handler.handle(mic, model);
//             verify(mic).pushObject(appenderMock);
//             verify(appenderMock).setContext(context);
//             verify(appenderMock).setName(appenderName);
//             verify(model, never()).markAsSkipped();
//             assertFalse(getPrivateBoolean(handler, "skipped"));
//             assertFalse(getPrivateBoolean(handler, "inError"));
//         }
//     }

//     @Test
//     void handle_appenderNameSubstitutionIsApplied() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String placeholder = "${appName}";
//         String substituted = "dynamicAppender";
//         String className = "com.example.DynamicAppender";
//         when(mic.subst(placeholder)).thenReturn(substituted);
//         when(mic.hasDependers(substituted)).thenReturn(true);
//         when(mic.getImport(className)).thenReturn(className);
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(placeholder);
//         when(model.getClassName()).thenReturn(className);
//         @SuppressWarnings("unchecked")
//         Appender<Object> appenderMock = mock(Appender.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(className, Appender.class, context)).thenReturn(appenderMock);
//             handler.handle(mic, model);
//             verify(mic).pushObject(appenderMock);
//             verify(appenderMock).setContext(context);
//             verify(appenderMock).setName(substituted);
//             verify(model, never()).markAsSkipped();
//             assertFalse(getPrivateBoolean(handler, "skipped"));
//             assertFalse(getPrivateBoolean(handler, "inError"));
//         }
//     }

//     @Test
//     void handle_nonAppenderClassInstantiation_throwsModelHandlerException() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "badAppender";
//         String className = "java.lang.String";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(true);
//         when(mic.getImport(className)).thenReturn(className);
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn(className);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(className, Appender.class, context)).thenReturn("I am not an Appender");
//             ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertTrue(thrown.getCause() instanceof ClassCastException);
//             assertTrue(getPrivateBoolean(handler, "inError"));
//             verify(mic, never()).pushObject(any());
//         }
//     }

//     @Test
//     void handle_nullClassName_throwsModelHandlerException() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "nullClassAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(true);
//         when(mic.getImport(null)).thenReturn(null);
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn(null);
//         IllegalArgumentException cause = new IllegalArgumentException("class name is null");
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(null, Appender.class, context)).thenThrow(cause);
//             ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertSame(cause, thrown.getCause());
//             assertTrue(getPrivateBoolean(handler, "inError"));
//             verify(mic, never()).pushObject(any());
//         }
//     }

//     @Test
//     void handle_pushObjectThrows_throwsModelHandlerException() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "pushFailAppender";
//         String className = "com.example.GoodAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(true);
//         when(mic.getImport(className)).thenReturn(className);
//         doThrow(new RuntimeException("push failed")).when(mic).pushObject(any());
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn(className);
//         @SuppressWarnings("unchecked")
//         Appender<Object> appenderMock = mock(Appender.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(className, Appender.class, context)).thenReturn(appenderMock);
//             ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertTrue(thrown.getCause() instanceof RuntimeException);
//             assertEquals("push failed", thrown.getCause().getMessage());
//             assertTrue(getPrivateBoolean(handler, "inError"));
//         }
//     }

//     @Test
//     void handle_importResolutionThrows_propagatesException() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "importFailAppender";
//         String className = "com.example.UnknownAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenReturn(true);
//         when(mic.getImport(className)).thenThrow(new ClassNotFoundException("class not found"));
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn(className);
//         ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//         assertTrue(thrown.getCause() instanceof ClassNotFoundException);
//         assertEquals("class not found", thrown.getCause().getMessage());
//         // flags should stay at default values because the method never entered the try‑block
//         assertFalse(getPrivateBoolean(handler, "skipped"));
//         assertFalse(getPrivateBoolean(handler, "inError"));
//     }

//     @Test
//     void handle_nameSubstitutionThrows_propagatesException() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String placeholder = "${badName}";
//         when(mic.subst(placeholder)).thenThrow(new IllegalArgumentException("bad substitution"));
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(placeholder);
//         when(model.getClassName()).thenReturn("com.example.AnyAppender");
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, model));
//         assertEquals("bad substitution", thrown.getMessage());
//         assertFalse(getPrivateBoolean(handler, "skipped"));
//         assertFalse(getPrivateBoolean(handler, "inError"));
//     }

//     @Test
//     void handle_dependerCheckThrows_propagatesException() throws Exception {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         String appenderName = "anyAppender";
//         when(mic.subst(appenderName)).thenReturn(appenderName);
//         when(mic.hasDependers(appenderName)).thenThrow(new NullPointerException("null dependers"));
//         AppenderModel model = mock(AppenderModel.class);
//         when(model.getName()).thenReturn(appenderName);
//         when(model.getClassName()).thenReturn("com.example.AnyAppender");
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> handler.handle(mic, model));
//         assertEquals("null dependers", thrown.getMessage());
//         assertFalse(getPrivateBoolean(handler, "skipped"));
//         assertFalse(getPrivateBoolean(handler, "inError"));
//     }
}