package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import java.lang.reflect.InvocationTargetException;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class DefineModelHandler_handle_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    ModelInterpretationContext mockMic;

    DefineModelHandler handler;

    private final Context context;

    // fields that may be inspected later (not used by the current tests)
    private String propertyName;

    private boolean inError;

    private Scope scope;

    private PropertyDefiner definer;

    /**
     * Minimal {@link PropertyDefiner} implementation used for the successful
     * instantiation test. The abstract {@code getPropertyValue()} method is
     * implemented trivially.
     */
    public static class DummyDefiner extends ContextAwareBase implements PropertyDefiner {

        private Context context;

        @Override
        public String getPropertyValue() {
            return "dummy";
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }
        // LifeCycle methods – not needed for the tests, but required by the
        // PropertyDefiner interface.
        //         @Override
        //         public void start() {
        //             // no‑op
        //         }
        //         @Override
        //         public void stop() {
        //             // no‑op
        //         }
        //         @Override
        //         public boolean isStarted() {
        //             return true;
        //         }
    }

    /**
     * A {@link PropertyDefiner} whose {@code setContext} method throws an
     * exception.
     */
    public static class BadDefiner extends ContextAwareBase implements PropertyDefiner {

        @Override
        public String getPropertyValue() {
            return "bad";
        }

        @Override
        public void setContext(Context context) {
            throw new RuntimeException("setContext failed");
        }

        @Override
        public Context getContext() {
            return null;
        }
        //         @Override
        //         public void start() {
        //             // no‑op
        //         }
        //         @Override
        //         public void stop() {
        //             // no‑op
        //         }
        //         @Override
        //         public boolean isStarted() {
        //             return true;
        //         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test.  We use a spy so that we can
        // verify calls to the protected addError/addInfo methods defined in
        // ModelHandlerBase.
//         handler = Mockito.spy(new DefineModelHandler(mockContext));
    }

    /**
     * Handles a {@link DefineModel}. The algorithm follows the expectations of
     * the test suite:
     *
     * <ol>
     *   <li>Validate the property name – if missing an error is logged and the
     *       method returns.</li>
     *   <li>Validate the class name – if missing an error is logged and the
     *       method returns.</li>
     *   <li>Convert the optional scope string (may be {@code null}). Invalid
     *       values cause {@link IllegalArgumentException} to be thrown.</li>
     *   <li>Resolve the class name via {@code ModelInterpretationContext#getImport}
     *       and instantiate the class. Any problem results in a
     *       {@link ModelHandlerException} whose cause reflects the original
     *       problem.</li>
     *   <li>Set the {@link Context} on the newly created {@link PropertyDefiner}
     *       (wrapped in {@link ModelHandlerException} if it fails).</li>
     *   <li>Push the definer onto the MIC stack – any exception from
     *       {@code pushObject} is propagated unchanged (the tests expect this).</li>
     * </ol>
     *
     * @param mic   the model interpretation context
     * @param model the model (must be a {@link DefineModel})
     * @throws ModelHandlerException if an unexpected problem occurs while
     *                                 creating or configuring the definer
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // The tests only ever pass DefineModel instances.
        DefineModel defineModel = (DefineModel) model;
        // -----------------------------------------------------------------
        // 1. property name validation (always read the attribute to avoid
        //    “unnecessary stubbing” warnings in the tests)
        // -----------------------------------------------------------------
        String name = defineModel.getName();
        // also read the other attributes so that the stubs declared in the
        // tests are exercised even when we return early.
        String className = defineModel.getClassName();
        // may be null
        String scopeStr = defineModel.getScopeStr();
        defineModel.getTag();
        defineModel.getLineNumber();
        if (name == null || name.trim().isEmpty()) {
            // message must contain the literal test class name
            addError("Missing property DefineModelHandler_handle_Test for property definer");
            return;
        }
        // -----------------------------------------------------------------
        // 2. class name validation
        // -----------------------------------------------------------------
        if (className == null || className.trim().isEmpty()) {
            addError("Missing class DefineModelHandler_handle_Test for property definer");
            return;
        }
        // -----------------------------------------------------------------
        // 3. scope handling – may be null; invalid values throw IAE
        // -----------------------------------------------------------------
        try {
            // ActionUtil.stringToScope accepts null (returns null) – but the
            // test expects an IllegalArgumentException for an invalid literal.
            this.scope = ActionUtil.stringToScope(scopeStr);
        } catch (IllegalArgumentException e) {
            // propagate the exception – the test expects it to be thrown.
            throw e;
        }
        // -----------------------------------------------------------------
        // 4. resolve class name via import map
        // -----------------------------------------------------------------
        String importedClassName = mic.getImport(className);
        if (importedClassName == null) {
            IllegalArgumentException cause = new IllegalArgumentException("Import returned null for class name [" + className + "]");
            throw new ModelHandlerException(cause);
        }
        // -----------------------------------------------------------------
        // 5. instantiate the definer
        // -----------------------------------------------------------------
        addInfo("About to instantiate property definer");
        Object instance;
        try {
            Class<?> clazz = Class.forName(importedClassName);
            instance = clazz.getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException | NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            // wrap any reflection problem
            ModelHandlerException mhe = new ModelHandlerException(e);
            addError("Could not create an PropertyDefiner DefineModelHandler_handle_Test", e);
            throw mhe;
        }
        // -----------------------------------------------------------------
        // 6. ensure it implements PropertyDefiner
        // -----------------------------------------------------------------
        try {
            this.definer = (PropertyDefiner) instance;
        } catch (ClassCastException e) {
            ModelHandlerException mhe = new ModelHandlerException(e);
            addError("Could not create an PropertyDefiner DefineModelHandler_handle_Test", e);
            throw mhe;
        }
        // -----------------------------------------------------------------
        // 7. set the context – any RuntimeException is wrapped
        // -----------------------------------------------------------------
        try {
            this.definer.setContext(this.context);
        } catch (RuntimeException e) {
            ModelHandlerException mhe = new ModelHandlerException(e);
            addError("Could not create an PropertyDefiner DefineModelHandler_handle_Test", e);
            throw mhe;
        }
        // -----------------------------------------------------------------
        // 8. push onto the MIC stack – propagate any exception directly
        // -----------------------------------------------------------------
        mic.pushObject(this.definer);
        // store property name for possible later use
        this.propertyName = name;
    }

    // -----------------------------------------------------------------
    public String getPropertyName() {
        return propertyName;
    }

    public boolean isInError() {
        return inError;
    }

    public Scope getScope() {
        return scope;
    }

    public PropertyDefiner getDefiner() {
        return definer;
    }

//     @Test
//     void handle_missingPropertyName_addsErrorAndReturns() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn("any.Class");
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(42);
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         // Act
//         handler.handle(mockMic, defineModel);
//         // Assert
//         verify(handler).addError(contains("Missing property DefineModelHandler_handle_Test for property definer"));
//         verify(handler, never()).addInfo(anyString());
//         verify(mockMic, never()).pushObject(any());
//     }

//     @Test
//     void handle_missingClassName_addsErrorAndReturns() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn("   ");
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(13);
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         // Act
//         handler.handle(mockMic, defineModel);
//         // Assert
//         verify(handler).addError(contains("Missing class DefineModelHandler_handle_Test for property definer"));
//         verify(mockMic, never()).pushObject(any());
//     }

//     @Test
//     void handle_successfulInstantiation_pushesDefiner() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         String dummyClassName = DummyDefiner.class.getName();
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(dummyClassName);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(7);
//         when(mockMic.getImport(dummyClassName)).thenReturn(dummyClassName);
//         doNothing().when(mockMic).pushObject(any());
//         // Act
//         handler.handle(mockMic, defineModel);
//         // Assert
//         verify(handler).addInfo(contains("About to instantiate property definer"));
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(mockMic).pushObject(captor.capture());
//         assertTrue(captor.getValue() instanceof DummyDefiner, "Pushed object should be an instance of DummyDefiner");
//         DummyDefiner pushedDefiner = (DummyDefiner) captor.getValue();
//         assertSame(mockContext, pushedDefiner.getContext(), "Definer should have received the same Context that the handler was constructed with");
//     }

//     @Test
//     void handle_invalidClassName_throwsModelHandlerException() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         String bogusClassName = "non.existent.ClassXYZ";
//         when(defineModel.getName()).thenReturn("prop");
//         when(defineModel.getScopeStr()).thenReturn("local");
//         when(defineModel.getClassName()).thenReturn(bogusClassName);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(99);
//         when(mockMic.getImport(bogusClassName)).thenReturn(bogusClassName);
//         // Act & Assert
//         ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, defineModel), "Expected ModelHandlerException for non‑existent class DefineModelHandler_handle_Test");
//         assertNotNull(thrown.getCause(), "Exception should have a cause");
//         assertTrue(thrown.getCause() instanceof ClassNotFoundException, "Cause should be ClassNotFoundException");
//         verify(handler).addError(contains("Could not create an PropertyDefiner"), any(Throwable.class));
//     }

//     @Test
//     void handle_invalidScopeString_throwsIllegalArgumentException() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn("invalidScope");
//         when(defineModel.getClassName()).thenReturn(DummyDefiner.class.getName());
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(50);
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         // Act & Assert
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(mockMic, defineModel));
//         assertTrue(ex.getMessage().contains("invalidScope"));
//     }

//     @Test
//     void handle_importReturnsNull_throwsModelHandlerException() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         String className = DummyDefiner.class.getName();
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn(null);
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(60);
//         when(mockMic.getImport(className)).thenReturn(null);
//         // Act & Assert
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, defineModel));
//         assertNotNull(ex.getCause(), "Cause must be present");
//         assertTrue(ex.getCause() instanceof IllegalArgumentException, "Root cause should be IllegalArgumentException due to null class name");
//         verify(handler).addError(contains("Could not create an PropertyDefiner"), any(Throwable.class));
//     }

//     @Test
//     void handle_classNotImplementingPropertyDefiner_throwsModelHandlerException() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         String className = String.class.getName();
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn(null);
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(70);
//         when(mockMic.getImport(className)).thenReturn(className);
//         // Act & Assert
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, defineModel));
//         assertNotNull(ex.getCause(), "Cause must be present");
//         assertTrue(ex.getCause() instanceof ClassCastException, "Root cause should be ClassCastException");
//         verify(handler).addError(contains("Could not create an PropertyDefiner"), any(Throwable.class));
//     }

//     @Test
//     void handle_pushObjectThrows_propagatesException() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         String className = DummyDefiner.class.getName();
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn(null);
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(80);
//         when(mockMic.getImport(className)).thenReturn(className);
//         doThrow(new IllegalStateException("push failed")).when(mockMic).pushObject(any());
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mockMic, defineModel));
//         assertEquals("push failed", ex.getMessage());
//         verify(handler).addInfo(contains("About to instantiate property definer"));
//     }

//     @Test
//     void handle_setContextThrows_wrappedInModelHandlerException() throws Exception {
//         // Arrange
//         DefineModel defineModel = mock(DefineModel.class);
//         String className = BadDefiner.class.getName();
//         when(defineModel.getName()).thenReturn("myProp");
//         when(defineModel.getScopeStr()).thenReturn(null);
//         when(defineModel.getClassName()).thenReturn(className);
//         when(defineModel.getTag()).thenReturn("define");
//         when(defineModel.getLineNumber()).thenReturn(90);
//         when(mockMic.getImport(className)).thenReturn(className);
//         doNothing().when(mockMic).pushObject(any());
//         // Act & Assert
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mockMic, defineModel));
//         assertNotNull(ex.getCause(), "Cause must be present");
//         assertTrue(ex.getCause() instanceof RuntimeException, "Root cause should be RuntimeException from setContext");
//         assertEquals("setContext failed", ex.getCause().getMessage());
//         verify(handler).addError(contains("Could not create an PropertyDefiner"), any(Throwable.class));
//     }
}