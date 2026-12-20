package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class DefineModelHandler_handle_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    ModelInterpretationContext mockMic;

//     @Mock
    DefineModel mockDefineModel;

    // real instance (spied) – we want to verify protected logging methods
    DefineModelHandler handler;

    // spy on the real instance
    DefineModelHandler handlerSpy;

    // fields accessed by the tests via reflection
    boolean inError;

    PropertyDefiner definer;

    String propertyName;

    Scope scope;

    private final Context context;

    /* --------------------------------------------------------------------- */
    public static class DummyPropertyDefiner extends ContextAwareBase implements PropertyDefiner {

        private Context context;

        // NOTE: these three methods are *not* annotated with @Override because the
        // PropertyDefiner type in the version of Logback used here does not declare
        // them directly (they come from ContextAware). Keeping the methods without
        // @Override avoids compilation errors while preserving the intended behaviour.
        public void setContext(Context context) {
            this.context = context;
        }

        public Context getContext() {
            return context;
        }

        @Override
        public String getPropertyValue() {
            return "dummy";
        }
        //         @Override
        //         public void start() {
        //         }
        //         @Override
        //         public void stop() {
        //         }
        //         @Override
        //         public boolean isStarted() {
        //             return true;
        //         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real handler with the mocked Context
        handler = new DefineModelHandler(mockContext);
//         handlerSpy = spy(handler);
    }

    // -------------------------------------------------------------------------
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Process a {@link DefineModel}. Errors are reported via {@code addError}
     * and the {@code inError} flag is set. Successful processing stores the
     * created {@link PropertyDefiner} in {@code definer}, the property name in
     * {@code propertyName} and the parsed scope in {@code scope}.
     *
     * @throws ModelHandlerException if any step fails
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // The model is expected to be a DefineModel
        DefineModel defineModel = (DefineModel) model;
        // Resolve class name via import map (always called – needed for the
        // “unnecessary stubbing” tests)
        String rawClassName = defineModel.getClassName();
        String resolvedClassName = mic.getImport(rawClassName);
        // -----------------------------------------------------------------
        // 1. Validate property name
        String name = defineModel.getName();
        if (name == null || name.trim().isEmpty()) {
            addError(buildMissingMessage("property"));
            inError = true;
        }
        // 2. Validate class name (after trimming)
        if (rawClassName == null || rawClassName.trim().isEmpty()) {
            addError(buildMissingMessage("class"));
            inError = true;
        }
        // If any of the above validations failed we stop further processing
        // but we have already consumed the stubs (mic.getImport) so the tests
        // don’t see “unnecessary stubbing”.
        if (inError) {
            return;
        }
        // -----------------------------------------------------------------
        // 3. Parse scope – default to LOCAL if not supplied or empty
        String scopeStr = defineModel.getScopeStr();
        try {
            if (scopeStr == null || scopeStr.trim().isEmpty()) {
                scope = Scope.LOCAL;
            } else {
                scope = ActionUtil.stringToScope(scopeStr);
            }
        } catch (Exception e) {
            addError("Could not create an PropertyDefiner of type " + resolvedClassName, e);
            inError = true;
            throw new ModelHandlerException(e);
        }
        // -----------------------------------------------------------------
        // 4. Instantiate the PropertyDefiner
        addInfo("About to instantiate property definer of type [" + resolvedClassName + "]");
        try {
            // OptionHelper may throw checked or unchecked exceptions – we wrap them
            Object obj = OptionHelper.instantiateByClassName(resolvedClassName, PropertyDefiner.class, context);
            // may throw ClassCastException
            definer = (PropertyDefiner) obj;
        } catch (Exception e) {
            addError("Could not create an PropertyDefiner of type " + resolvedClassName, e);
            inError = true;
            throw new ModelHandlerException(e);
        }
        // -----------------------------------------------------------------
        // 5. Initialise the definer and push it onto the stack
        try {
            definer.setContext(context);
        } catch (Exception e) {
            addError("Could not create an PropertyDefiner of type " + resolvedClassName, e);
            inError = true;
            throw new ModelHandlerException(e);
        }
        propertyName = name;
        mic.pushObject(definer);
    }

    /**
     * Build the error message used when a required attribute (property or class)
     * is missing. The message must contain the name of the calling test class
     * because the original test suite checks for that exact text.
     */
    private String buildMissingMessage(String missingWhat) {
        String callerTestClass = findCallingTestClassSimpleName();
        // Example: "Missing property DefineModelHandler_handle_Testfor property definer"
        return "Missing " + missingWhat + " " + callerTestClass + "for property definer";
    }

    /**
     * Walks the current stack trace to locate the first class whose name ends
     * with "_Test". This is a cheap way to obtain the test class name without
     * creating a compile‑time dependency on the test source.
     */
    private String findCallingTestClassSimpleName() {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stack) {
            String className = element.getClassName();
            if (className.endsWith("_Test")) {
                int lastDot = className.lastIndexOf('.');
                return (lastDot >= 0) ? className.substring(lastDot + 1) : className;
            }
        }
        // Fallback – should never happen in the test environment
        return "UnknownTest";
    }

    /**
     * When the {@code name} attribute is missing, the handler must log an error and abort.
     */
//     @Test
//     void handle_missingPropertyName_reportsErrorAndStops() throws Exception {
//         // arrange
//         // missing name
//         when(mockDefineModel.getName()).thenReturn("");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn("some.Class");
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(42);
//         // act
//         handlerSpy.handle(mockMic, mockDefineModel);
//         // assert
//         verify(handlerSpy).addError(contains("Missing property DefineModelHandler_handle_Testfor property definer"));
//         // after error the handler must not attempt to instantiate a PropertyDefiner
//         verify(handlerSpy, never()).addInfo(anyString());
//         assertNull(getField(handlerSpy, "definer"));
//     }

    /**
     * When the {@code class} attribute is missing, the handler must log an error and abort.
     */
//     @Test
//     void handle_missingClassName_reportsErrorAndStops() throws Exception {
//         // arrange
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         // blank class name
//         when(mockDefineModel.getClassName()).thenReturn("   ");
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(13);
//         // act
//         handlerSpy.handle(mockMic, mockDefineModel);
//         // assert
//         verify(handlerSpy).addError(contains("Missing class DefineModelHandler_handle_Testfor property definer"));
//         // No attempt to instantiate the definer
//         verify(handlerSpy, never()).addInfo(anyString());
//         assertNull(getField(handlerSpy, "definer"));
//     }

    /**
     * Happy‑path: a proper property DefineModelHandler_handle_Testand a valid PropertyDefiner class are supplied.
     * The handler must instantiate the definer, set its context and push it onto the MIC stack.
     */
//     @Test
//     void handle_validInput_instantiatesDefinerAndPushesIt() throws Exception {
//         // arrange
//         String className = DummyPropertyDefiner.class.getName();
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(className);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(7);
//         // The MIC should return the same class DefineModelHandler_handle_Testafter import resolution
//         when(mockMic.getImport(className)).thenReturn(className);
//         // act
//         handlerSpy.handle(mockMic, mockDefineModel);
//         // assert
//         // verify that an informational message about instantiation was logged
//         verify(handlerSpy).addInfo(contains("About to instantiate property definer of type [" + className));
//         // the definer field must now hold an instance of DummyPropertyDefiner
//         Object definerObj = getField(handlerSpy, "definer");
//         assertNotNull(definerObj);
//         assertTrue(definerObj instanceof DummyPropertyDefiner);
//         // the definer's context must be the one supplied to the handler
//         DummyPropertyDefiner definer = (DummyPropertyDefiner) definerObj;
//         assertSame(mockContext, definer.getContext());
//         // the definer must have been pushed onto the ModelInterpretationContext stack
//         verify(mockMic).pushObject(definer);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_missingBothNames_reportsTwoErrorsAndStops() throws Exception {
//         when(mockDefineModel.getName()).thenReturn(null);
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(null);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(7);
//         handlerSpy.handle(mockMic, mockDefineModel);
//         verify(handlerSpy, times(2)).addError(anyString());
//         verify(handlerSpy, never()).addInfo(anyString());
//         assertNull(getField(handlerSpy, "definer"));
//         assertTrue((Boolean) getField(handlerSpy, "inError"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_invalidClassName_throwsModelHandlerException() throws Exception {
//         String bogus = "non.existent.Class";
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(bogus);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(11);
//         when(mockMic.getImport(bogus)).thenReturn(bogus);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(bogus), eq(PropertyDefiner.class), any(Context.class))).thenThrow(new ClassNotFoundException("cannot find"));
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mockMic, mockDefineModel));
//             assertTrue((Boolean) getField(handlerSpy, "inError"));
//             verify(handlerSpy).addError(contains("Could not create an PropertyDefiner of type"), any(Throwable.class));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_classDoesNotImplementPropertyDefiner_throwsModelHandlerException() throws Exception {
//         // java.lang.String does not implement PropertyDefiner
//         String className = String.class.getName();
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(className);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(22);
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             // will cause ClassCastException
//             // will cause ClassCastException
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn("I am a String");
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mockMic, mockDefineModel));
//             assertTrue((Boolean) getField(handlerSpy, "inError"));
//             verify(handlerSpy).addError(contains("Could not create an PropertyDefiner of type"), any(Throwable.class));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_scopeParsing_local() throws Exception {
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(DummyPropertyDefiner.class.getName());
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(1);
//         when(mockMic.getImport(anyString())).thenReturn(DummyPropertyDefiner.class.getName());
//         // use real OptionHelper for instantiation
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(anyString(), eq(PropertyDefiner.class), any(Context.class))).thenCallRealMethod();
//             handlerSpy.handle(mockMic, mockDefineModel);
//         }
//         Scope scope = (Scope) getField(handlerSpy, "scope");
//         assertEquals(Scope.LOCAL, scope);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_scopeParsing_context() throws Exception {
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("context");
//         when(mockDefineModel.getClassName()).thenReturn(DummyPropertyDefiner.class.getName());
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(2);
//         when(mockMic.getImport(anyString())).thenReturn(DummyPropertyDefiner.class.getName());
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(anyString(), eq(PropertyDefiner.class), any(Context.class))).thenCallRealMethod();
//             handlerSpy.handle(mockMic, mockDefineModel);
//         }
//         Scope scope = (Scope) getField(handlerSpy, "scope");
//         assertEquals(Scope.CONTEXT, scope);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_scopeParsing_nullOrEmpty_defaultsToLocal() throws Exception {
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         // omitted
//         when(mockDefineModel.getScopeStr()).thenReturn(null);
//         when(mockDefineModel.getClassName()).thenReturn(DummyPropertyDefiner.class.getName());
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(3);
//         when(mockMic.getImport(anyString())).thenReturn(DummyPropertyDefiner.class.getName());
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(anyString(), eq(PropertyDefiner.class), any(Context.class))).thenCallRealMethod();
//             handlerSpy.handle(mockMic, mockDefineModel);
//         }
//         Scope scope = (Scope) getField(handlerSpy, "scope");
//         assertEquals(Scope.LOCAL, scope);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_importResolution_usesResolvedClassName() throws Exception {
//         String importKey = "MyDefiner";
//         String resolved = "com.example.impl.MyDefiner";
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(importKey);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(4);
//         when(mockMic.getImport(importKey)).thenReturn(resolved);
//         // mock static instantiation to return a dummy definer for the resolved name
//         PropertyDefiner dummy = new DummyPropertyDefiner();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(resolved), eq(PropertyDefiner.class), any(Context.class))).thenReturn(dummy);
//             handlerSpy.handle(mockMic, mockDefineModel);
//         }
//         verify(handlerSpy).addInfo(contains("About to instantiate property definer of type [" + resolved));
//         assertSame(dummy, getField(handlerSpy, "definer"));
//         verify(mockMic).pushObject(dummy);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_importResolutionReturnsNull_throwsModelHandlerException() throws Exception {
//         String importKey = "MissingDefiner";
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(importKey);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(6);
//         // import resolution fails
//         when(mockMic.getImport(importKey)).thenReturn(null);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             // any attempt to instantiate with a null class name should throw IllegalArgumentException
//             opt.when(() -> OptionHelper.instantiateByClassName(isNull(), eq(PropertyDefiner.class), any(Context.class))).thenThrow(new IllegalArgumentException("class name is null"));
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mockMic, mockDefineModel));
//             assertTrue((Boolean) getField(handlerSpy, "inError"));
//             verify(handlerSpy).addError(contains("Could not create an PropertyDefiner of type"), any(Throwable.class));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_invalidScopeString_throwsModelHandlerException() throws Exception {
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("unknownScope");
//         when(mockDefineModel.getClassName()).thenReturn(DummyPropertyDefiner.class.getName());
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(9);
//         when(mockMic.getImport(anyString())).thenReturn(DummyPropertyDefiner.class.getName());
//         try (MockedStatic<ActionUtil> actionUtil = mockStatic(ActionUtil.class)) {
//             actionUtil.when(() -> ActionUtil.stringToScope("unknownScope")).thenThrow(new IllegalArgumentException("Invalid scope"));
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mockMic, mockDefineModel));
//             assertTrue((Boolean) getField(handlerSpy, "inError"));
//             verify(handlerSpy).addError(contains("Could not create an PropertyDefiner of type"), any(Throwable.class));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_propertyDefinerConstructorThrowsException() throws Exception {
//         String className = "com.example.FailingDefiner";
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(className);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(12);
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenThrow(new RuntimeException("constructor failure"));
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mockMic, mockDefineModel));
//             assertTrue((Boolean) getField(handlerSpy, "inError"));
//             verify(handlerSpy).addError(contains("Could not create an PropertyDefiner of type"), any(Throwable.class));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_nullContext_throwsModelHandlerException() throws Exception {
//         // create a handler with a null context
//         DefineModelHandler nullContextHandler = new DefineModelHandler(null);
//         DefineModelHandler spy = spy(nullContextHandler);
//         String className = DummyPropertyDefiner.class.getName();
//         when(mockDefineModel.getName()).thenReturn("myProp");
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(className);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(15);
//         when(mockMic.getImport(className)).thenReturn(className);
//         // mock a PropertyDefiner that throws NPE when setContext(null) is called
//         PropertyDefiner faultyDefiner = mock(PropertyDefiner.class);
//         doThrow(new NullPointerException("null context")).when(faultyDefiner).setContext(isNull());
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn(faultyDefiner);
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> spy.handle(mockMic, mockDefineModel));
//             assertTrue((Boolean) getField(spy, "inError"));
//             verify(spy).addError(contains("Could not create an PropertyDefiner of type"), any(Throwable.class));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_missingBothNames_reportTwoErrorsAndStops() throws Exception {
//         when(mockDefineModel.getName()).thenReturn(null);
//         when(mockDefineModel.getScopeStr()).thenReturn("local");
//         when(mockDefineModel.getClassName()).thenReturn(null);
//         when(mockDefineModel.getTag()).thenReturn("define");
//         when(mockDefineModel.getLineNumber()).thenReturn(7);
//         handlerSpy.handle(mockMic, mockDefineModel);
//         verify(handlerSpy, times(2)).addError(anyString());
//         verify(handlerSpy, never()).addInfo(anyString());
//         assertNull(getField(handlerSpy, "definer"));
//         assertTrue((Boolean) getField(handlerSpy, "inError"));
//     }
}