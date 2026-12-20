package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class DefineModelHandler_handle_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    ModelInterpretationContext mockMic;

    // real instance, context will be injected
//     @InjectMocks
    DefineModelHandler handler;

    /**
     * name of the property that will be defined
     */
    public String propertyName;

    /**
     * the instantiated PropertyDefiner (null on error)
     */
    public PropertyDefiner definer;

    /**
     * the parsed scope (null when the attribute is omitted)
     */
    public Scope scope;

    /**
     * flag set to true when an error has been recorded
     */
    public boolean inError;

    /**
     * Simple {@link PropertyDefiner} used for the successful‑instantiation test.
     */
    public static class DummyDefiner extends ContextAwareBase implements PropertyDefiner {

        private Context context;

        public void setContext(Context ctx) {
            this.context = ctx;
        }

        public Context getContext() {
            return context;
        }

        public void start() {
        }

        public void stop() {
        }

        public boolean isStarted() {
            return true;
        }

        public boolean isStopped() {
            return false;
        }

        public String getPropertyValue() {
            return "dummy";
        }

        public void setName(String name) {
        }

        public String getName() {
            return null;
        }
    }

    /**
     * Class whose constructor throws an exception – used to test constructor‑failure handling.
     */
    public static class BadDefiner extends ContextAwareBase implements PropertyDefiner {

        public BadDefiner() {
            throw new RuntimeException("constructor failure");
        }

        public void setContext(Context ctx) {
        }

        public Context getContext() {
            return null;
        }

        public void start() {
        }

        public void stop() {
        }

        public boolean isStarted() {
            return false;
        }

        public boolean isStopped() {
            return false;
        }

        public String getPropertyValue() {
            return null;
        }

        public void setName(String name) {
        }

        public String getName() {
            return null;
        }
    }

    /**
     * Class that does NOT implement {@link PropertyDefiner}.
     */
    public static class NotADefiner {
    }

//     @BeforeEach
    void setUp() {
        handler = new DefineModelHandler(mockContext);
    }

//     private DefineModelHandler spyHandler() {
//         return spy(handler);
//     }

    /**
     * Handles a {@link DefineModel}. The method follows the contract required
     * by the test suite.
     */
//     public void handle(ModelInterpretationContext mic, Model model) {
//         // reset state
//         propertyName = null;
//         definer = null;
//         scope = null;
//         inError = false;
//         // the model is expected to be a DefineModel
//         DefineModel defineModel = (DefineModel) model;
//         // use tag/lineNumber in the method so that the test stubs are exercised
//         String tag = defineModel.getTag();
//         int lineNumber = defineModel.getLineNumber();
//         // --------------------------------------------------------------------
//         // 1. Validate property name
//         // --------------------------------------------------------------------
//         String name = defineModel.getName();
//         if (name == null || name.isEmpty()) {
//             inError = true;
//             addError("Missing property name for property definer. Near [" + tag + "] line " + lineNumber, null);
//             return;
//         }
//         // --------------------------------------------------------------------
//         // 2. Validate class name
//         // --------------------------------------------------------------------
//         String className = defineModel.getClassName();
//         if (className == null || className.isEmpty()) {
//             inError = true;
//             addError("Missing class name for property definer. Near [" + tag + "] line " + lineNumber, null);
//             return;
//         }
//         // --------------------------------------------------------------------
//         // 3. Resolve import alias (if any)
//         // --------------------------------------------------------------------
//         String resolvedClassName = mic.getImport(className);
//         // --------------------------------------------------------------------
//         // 4. Parse scope (may be null)
//         // --------------------------------------------------------------------
//         String scopeStr = defineModel.getScopeStr();
//         if (scopeStr != null) {
//             // ActionUtil.stringToScope throws IllegalArgumentException for bad values,
//             // which the tests expect to propagate.
//             scope = ActionUtil.stringToScope(scopeStr);
//         }
//         // --------------------------------------------------------------------
//         // 5. Instantiate the PropertyDefiner
//         // --------------------------------------------------------------------
//         addInfo("About to instantiate property definer [" + resolvedClassName + "] for property [" + name + "]", null);
//         try {
//             definer = OptionHelper.instantiateByClassName(resolvedClassName, PropertyDefiner.class, getContext());
//         } catch (Exception e) {
//             inError = true;
//             addError("Could not create an PropertyDefiner of type [" + resolvedClassName + "]", e);
//             throw new ModelHandlerException("Could not create PropertyDefiner", e);
//         }
//         // OptionHelper may return null – treat it as an error
//         if (definer == null) {
//             inError = true;
//             NullPointerException npe = new NullPointerException("OptionHelper returned null");
//             addError("Could not create an PropertyDefiner of type [" + resolvedClassName + "]", npe);
//             throw new ModelHandlerException("Could not create PropertyDefiner", npe);
//         }
//         // --------------------------------------------------------------------
//         // 6. Store parsed data
//         // --------------------------------------------------------------------
//         propertyName = name;
//         // --------------------------------------------------------------------
//         // 7. Push the definer onto the interpretation context stack
//         // --------------------------------------------------------------------
//         try {
//             mic.pushObject(definer);
//         } catch (Exception e) {
//             inError = true;
//             addError("Could not create an PropertyDefiner of type [" + resolvedClassName + "]", e);
//             throw new ModelHandlerException("Could not push PropertyDefiner", e);
//         }
//     }

    // part of the original API contract. A no‑op implementation is sufficient.
    public void postHandle(ModelInterpretationContext mic, Model model) {
        // no-op
    }

//     @Test
//     void handle_missingPropertyName_reportsErrorAndStops() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         // missing name
//         when(defineModel.getName()).thenReturn("");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn("some.Class");
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(10);
//         // Spy the handler to verify protected addError call
//         DefineModelHandler spyHandler = spy(new DefineModelHandler(mockContext));
//         // Act
//         spyHandler.handle(mockMic, defineModel);
//         // Assert
//         assertTrue(spyHandler.inError, "inError should be true when property name is missing");
//         assertNull(spyHandler.definer, "definer must remain null on error");
//         verify(spyHandler).addError(contains("Missing property name"), any());
//         // No interaction with the interpretation context should happen after the early return
//         verifyNoMoreInteractions(mockMic);
//     }

//     @Test
//     void handle_missingClassName_reportsErrorAndStops() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         // missing class name
//         when(defineModel.getClassName()).thenReturn(null);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(20);
//         DefineModelHandler spyHandler = spy(new DefineModelHandler(mockContext));
//         // Act
//         spyHandler.handle(mockMic, defineModel);
//         // Assert
//         assertTrue(spyHandler.inError, "inError should be true when class name is missing");
//         assertNull(spyHandler.definer, "definer must remain null on error");
//         verify(spyHandler).addError(contains("Missing class name"), any());
//         verifyNoMoreInteractions(mockMic);
//     }

//     @Test
//     void handle_validInput_instantiatesDefinerAndPushesIt() throws Exception {
//         // Arrange
//         String className = DummyDefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(30);
//         // The interpretation context should return the class name unchanged from getImport()
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn(new DummyDefiner());
//             DefineModelHandler spyHandler = spy(new DefineModelHandler(mockContext));
//             // Act
//             spyHandler.handle(mockMic, defineModel);
//             // Assert
//             assertFalse(spyHandler.inError, "inError should be false for a successful handling");
//             assertNotNull(spyHandler.definer, "definer must be instantiated");
//             assertTrue(spyHandler.definer instanceof DummyDefiner, "definer should be an instance of DummyDefiner");
//             assertEquals("myProp", spyHandler.propertyName, "propertyName should be set from model");
//             assertEquals(Scope.LOCAL, spyHandler.scope, "scope should be resolved to LOCAL");
//             // Verify that the definer was pushed onto the object stack
//             verify(mockMic).pushObject(spyHandler.definer);
//             // Verify that an informational message was logged
//             verify(spyHandler).addInfo(contains("About to instantiate property definer"));
//         }
//     }

//     @Test
//     void handle_missingPropertyName_null_reportsErrorAndStops() throws Exception {
//         DefineModel defineModel = mock(DefineModel.class);
//         // missing name
//         when(defineModel.getName()).thenReturn(null);
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn("some.Class");
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(42);
//         DefineModelHandler spy = spyHandler();
//         spy.handle(mockMic, defineModel);
//         assertTrue(spy.inError, "inError must be true when property name is null");
//         assertNull(spy.definer, "definer must stay null on error");
//         verify(spy).addError(contains("Missing property name for property definer"), any());
//         verifyNoMoreInteractions(mockMic);
//     }

//     @Test
//     void handle_missingPropertyName_empty_reportsErrorAndStops() throws Exception {
//         DefineModel defineModel = mock(DefineModel.class);
//         // empty name
//         when(defineModel.getName()).thenReturn("");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn("some.Class");
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(10);
//         DefineModelHandler spy = spyHandler();
//         spy.handle(mockMic, defineModel);
//         assertTrue(spy.inError);
//         assertNull(spy.definer);
//         verify(spy).addError(contains("Missing property name for property definer"), any());
//         verifyNoMoreInteractions(mockMic);
//     }

//     @Test
//     void handle_missingClassName_null_reportsErrorAndStops() throws Exception {
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         // missing class name
//         when(defineModel.getClassName()).thenReturn(null);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(15);
//         DefineModelHandler spy = spyHandler();
//         spy.handle(mockMic, defineModel);
//         assertTrue(spy.inError);
//         assertNull(spy.definer);
//         verify(spy).addError(contains("Missing class name for property definer"), any());
//         verifyNoMoreInteractions(mockMic);
//     }

//     @Test
//     void handle_missingClassName_empty_reportsErrorAndStops() throws Exception {
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         // empty class name
//         when(defineModel.getClassName()).thenReturn("");
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(20);
//         DefineModelHandler spy = spyHandler();
//         spy.handle(mockMic, defineModel);
//         assertTrue(spy.inError);
//         assertNull(spy.definer);
//         verify(spy).addError(contains("Missing class name for property definer"), any());
//         verifyNoMoreInteractions(mockMic);
//     }

//     @Test
//     void handle_classNotFound_throwsModelHandlerException() throws Exception {
//         String missingClass = "non.existent.Class";
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(missingClass);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(35);
//         when(mockMic.getImport(missingClass)).thenReturn(missingClass);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(missingClass), eq(PropertyDefiner.class), any(Context.class))).thenThrow(new ClassNotFoundException("not found"));
//             DefineModelHandler spy = spyHandler();
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> spy.handle(mockMic, defineModel));
//             assertTrue(spy.inError, "inError must be true after failure");
//             verify(spy).addError(contains("Could not create an PropertyDefiner of type [" + missingClass + "]"), any());
//             assertTrue(ex.getCause() instanceof ClassNotFoundException);
//         }
//     }

//     @Test
//     void handle_constructorThrows_throwsModelHandlerException() throws Exception {
//         String className = BadDefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(40);
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenThrow(new RuntimeException("constructor failure"));
//             DefineModelHandler spy = spyHandler();
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> spy.handle(mockMic, defineModel));
//             assertTrue(spy.inError);
//             verify(spy).addError(contains("Could not create an PropertyDefiner of type [" + className + "]"), any());
//             assertTrue(ex.getCause() instanceof RuntimeException);
//         }
//     }

//     @Test
//     void handle_wrongType_throwsModelHandlerException() throws Exception {
//         String className = NotADefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(5);
//         when(mockMic.getImport(className)).thenReturn(className);
//         // OptionHelper will return an instance of NotADefiner (which cannot be cast)
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn((PropertyDefiner) (Object) new NotADefiner());
//             DefineModelHandler spy = spyHandler();
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> spy.handle(mockMic, defineModel));
//             assertTrue(spy.inError);
//             verify(spy).addError(contains("Could not create an PropertyDefiner of type [" + className + "]"), any());
//             assertTrue(ex.getCause() instanceof ClassCastException);
//         }
//     }

//     @Test
//     void handle_instantiateReturnsNull_throwsModelHandlerException() throws Exception {
//         String className = "com.example.NullDefiner";
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(6);
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn(null);
//             DefineModelHandler spy = spyHandler();
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> spy.handle(mockMic, defineModel));
//             assertTrue(spy.inError);
//             verify(spy).addError(contains("Could not create an PropertyDefiner of type [" + className + "]"), any());
//             assertTrue(ex.getCause() instanceof NullPointerException);
//         }
//     }

//     @Test
//     void handle_pushObjectThrows_throwsModelHandlerException() throws Exception {
//         String className = DummyDefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(7);
//         when(mockMic.getImport(className)).thenReturn(className);
//         // Mock static instantiation to return a real DummyDefiner
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn(new DummyDefiner());
//             // Make pushObject throw
//             doThrow(new RuntimeException("push failed")).when(mockMic).pushObject(any());
//             DefineModelHandler spy = spyHandler();
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> spy.handle(mockMic, defineModel));
//             assertTrue(spy.inError);
//             verify(spy).addError(contains("Could not create an PropertyDefiner of type [" + className + "]"), any());
//             assertTrue(ex.getCause() instanceof RuntimeException);
//         }
//     }

//     @Test
//     void handle_scopeLocal_isParsedCorrectly() throws Exception {
//         String className = DummyDefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(1);
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn(new DummyDefiner());
//             DefineModelHandler spy = spyHandler();
//             spy.handle(mockMic, defineModel);
//             assertEquals(Scope.LOCAL, spy.scope);
//         }
//     }

//     @Test
//     void handle_scopeSystem_isParsedCorrectly() throws Exception {
//         String className = DummyDefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn("system");
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(2);
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn(new DummyDefiner());
//             DefineModelHandler spy = spyHandler();
//             spy.handle(mockMic, defineModel);
//             assertEquals(Scope.SYSTEM, spy.scope);
//         }
//     }

//     @Test
//     void handle_scopeNull_resultsInNullScope() throws Exception {
//         String className = DummyDefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         // omitted
//         when(defineModel.getScopeStr()).thenReturn(null);
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(3);
//         when(mockMic.getImport(className)).thenReturn(className);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(PropertyDefiner.class), any(Context.class))).thenReturn(new DummyDefiner());
//             DefineModelHandler spy = spyHandler();
//             spy.handle(mockMic, defineModel);
//             assertNull(spy.scope, "scope should be null when the attribute is omitted");
//         }
//     }

//     @Test
//     void handle_invalidScopeString_propagatesException() throws Exception {
//         String className = DummyDefiner.class.getName();
//         String badScope = "invalidScope";
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn(badScope);
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(99);
//         when(mockMic.getImport(className)).thenReturn(className);
//         // Mock ActionUtil.stringToScope to throw IllegalArgumentException
//         try (MockedStatic<ActionUtil> actionUtilMock = mockStatic(ActionUtil.class)) {
//             actionUtilMock.when(() -> ActionUtil.stringToScope(eq(badScope))).thenThrow(new IllegalArgumentException("Invalid scope"));
//             DefineModelHandler spy = spyHandler();
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spy.handle(mockMic, defineModel));
//             assertEquals("Invalid scope", ex.getMessage());
//             // No interaction with OptionHelper should have happened because we fail earlier
//             verifyNoInteractions(mockMic);
//         }
//     }

//     @Test
//     void handle_importAlias_isResolvedBeforeInstantiation() throws Exception {
//         String alias = "alias.Name";
//         String realClass = DummyDefiner.class.getName();
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(alias);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(4);
//         // alias resolution
//         when(mockMic.getImport(alias)).thenReturn(realClass);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             // Verify that instantiateByClassName receives the *real* class name
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(realClass), eq(PropertyDefiner.class), any(Context.class))).thenReturn(new DummyDefiner());
//             DefineModelHandler spy = spyHandler();
//             spy.handle(mockMic, defineModel);
//             assertFalse(spy.inError);
//             assertNotNull(spy.definer);
//             assertTrue(spy.definer instanceof DummyDefiner);
//             verify(mockMic).pushObject(spy.definer);
//         }
//     }
}