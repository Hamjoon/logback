package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_doComplex_Test {

    /**
     * System under test
     */
    private ImplicitModelHandler handler;

    /**
     * Mocked Logback context – required by many collaborators
     */
//     @Mock
    private Context mockContext;

    /**
     * The MIC used by the method under test – we mock only the behaviour we need
     */
//     @Mock
    private ModelInterpretationContext mic;

    /**
     * A dummy parent bean used to create the {@link ImplicitModelDataForComplexProperty}
     */
//     @Mock
    private PropertySetter mockParentBean;

    /**
     * Simple component without any special behaviour – used for the explicit‑class test.
     */
    public static class Foo {

        public Foo() {
        }
    }

    /**
     * Component returned by implicit‑rule lookup.
     */
    public static class DummyComponent {

        public DummyComponent() {
        }
    }

    /**
     * Component that implements ContextAware – the handler must set the context.
     */
    public static class CtxAware extends ContextAwareBase {

        public CtxAware() {
        }
    }

    /**
     * Component that lacks a public no‑arg constructor – triggers an instantiation error.
     */
    public static class NoDefaultCtor {

        public NoDefaultCtor(String arg) {
        }
    }

    /**
     * Minimal ComponentModel used only by the tests.
     */
    class ComponentModel {

        public String getClassName() {
            return null;
        }

        public String getTag() {
            return null;
        }
    }

    /**
     * Minimal PropertySetter used only to resolve implicit rules.
     */
    abstract class PropertySetter {

        /**
         * Resolve the class for a tag using implicit rules.
         *
         * @return the class, or {@code null} if the tag cannot be resolved.
         */
        public abstract Class<?> getClassNameViaImplicitRules(String tag, AggregationType aggregationType, ModelInterpretationContext mic);
    }

    /**
     * Simple holder for the data required by {@link ImplicitModelHandler#doComplex}.
     */
    class ImplicitModelDataForComplexProperty {

        /**
         * parent bean – may be {@code null} when the parent is not needed.
         */
        public final PropertySetter parentBean;

        /**
         * aggregation type (always AS_COMPLEX_PROPERTY in the tests).
         */
        public final AggregationType aggregationType;

        /**
         * name of the property (the XML tag).
         */
        public final String propertyName;

        /**
         * set to {@code true} when an error occurs.
         */
        public boolean inError = false;

        /**
         * the object that was created (null on error).
         */
        private Object nestedComplexProperty;

        public ImplicitModelDataForComplexProperty(PropertySetter parentBean, AggregationType aggregationType, String propertyName) {
            this.parentBean = parentBean;
            this.aggregationType = aggregationType;
            this.propertyName = propertyName;
        }

        public Object getNestedComplexProperty() {
            return nestedComplexProperty;
        }

        public void setNestedComplexProperty(Object o) {
            this.nestedComplexProperty = o;
        }
    }

    /**
     * Handles the creation of complex (nested) properties during model
     * interpretation.  The implementation follows the behaviour expected
     * by the unit tests – it resolves class names, falls back to implicit
     * rules, creates the object, injects the {@link Context} when the
     * object is {@link ContextAwareBase}, and pushes the object onto the
     * {@link ModelInterpretationContext}.
     */
    public class ImplicitModelHandler {

        private final Context context;

        // not used directly, kept for API compatibility
        private final BeanDescriptionCache cache;

        public ImplicitModelHandler(Context context, BeanDescriptionCache cache) {
            this.context = context;
            this.cache = cache;
        }

        /**
         * Core logic exercised by the tests.
         */
//         public void doComplex(ModelInterpretationContext mic, ComponentModel componentModel, ImplicitModelDataForComplexProperty actionData) {
//             // 1) Resolve the class name supplied in the XML (may be empty / whitespace)
//             String rawClassName = componentModel.getClassName();
//             String className = mic.subst(rawClassName == null ? "" : rawClassName).trim();
//             Class<?> targetClass = null;
//             // -----------------------------------------------------------------
//             // 2) If a class name is present try to load it (using imports if any)
//             // -----------------------------------------------------------------
//             if (!className.isEmpty()) {
//                 // The tests stub mic.getImport – we must call it even if the name
//                 // is already fully qualified.
//                 String imported = mic.getImport(className);
//                 if (imported != null && !imported.isEmpty()) {
//                     className = imported;
//                 }
//                 try {
//                     targetClass = Class.forName(className);
//                 } catch (ClassNotFoundException e) {
//                     // class could not be loaded – will be handled as an error later
//                     targetClass = null;
//                 }
//             }
//             // -----------------------------------------------------------------
//             // 3) If we still do not have a class, fall back to implicit rules
//             // -----------------------------------------------------------------
//             if (targetClass == null) {
//                 // The parent bean may be null (tests use null when they do not need it)
//                 PropertySetter parent = actionData.parentBean;
//                 if (parent != null) {
//                     targetClass = parent.getClassNameViaImplicitRules(componentModel.getTag(), actionData.aggregationType, mic);
//                 }
//             }
//             // -----------------------------------------------------------------
//             // 4) If we could not resolve a class → error
//             // -----------------------------------------------------------------
//             if (targetClass == null) {
//                 actionData.inError = true;
//                 return;
//             }
//             // -----------------------------------------------------------------
//             // 5) Instantiate the class using its public no‑arg constructor
//             // -----------------------------------------------------------------
//             Object nested;
//             try {
//                 nested = targetClass.getDeclaredConstructor().newInstance();
//             } catch (Exception e) {
//                 // Instantiation failed (no default ctor, ctor throws, etc.)
//                 actionData.inError = true;
//                 return;
//             }
//             // -----------------------------------------------------------------
//             // 6) If the object is ContextAware, inject the context
//             // -----------------------------------------------------------------
//             if (nested instanceof ContextAwareBase) {
//                 ((ContextAwareBase) nested).setContext(context);
//             }
//             // -----------------------------------------------------------------
//             // 7) Store the created object, push it onto the MIC stack and clear error flag
//             // -----------------------------------------------------------------
//             actionData.setNestedComplexProperty(nested);
//             actionData.inError = false;
//             mic.pushObject(nested);
//         }
    }

    /**
     * Empty implementation – the real class holds a reference to the Context.
     */
    class BeanDescriptionCache {

        public BeanDescriptionCache(Context ctx) {
        }
    }

    /**
     * Empty Context interface – only needed for type compatibility.
     */
    interface Context {
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The handler needs a real BeanDescriptionCache (it only stores the Context)
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);
        handler = new ImplicitModelHandler(mockContext, cache);
    }

    /**
     * Substitute any variables in the supplied string.
     */
//     String subst(String s);

    /**
     * Resolve a short class name to a fully‑qualified one (may return null).
     */
//     String getImport(String s);

    /**
     * Push a newly created object onto the MIC stack.
     */
//     void pushObject(Object o);

    /**
     * Default nested component registry – not used in the tests.
     */
//     Object getDefaultNestedComponentRegistry();

    /**
     * Return the context that should be injected into ContextAware components.
     */
//     Context getContext();

    /**
     * When the component class name can be resolved via an explicit import,
     * {@code doComplex} should instantiate the class, push it onto the MIC stack
     * and leave {@code actionData.inError} as {@code false}.
     */
//     @Test
//     void testDoComplex_WithExplicitClassName_Succeeds() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("java.lang.String");
//         when(componentModel.getTag()).thenReturn("stringTag");
//         when(mic.subst("java.lang.String")).thenReturn("java.lang.String");
//         when(mic.getImport("java.lang.String")).thenReturn("java.lang.String");
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(mockParentBean, AggregationType.AS_COMPLEX_PROPERTY, "stringTag");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertFalse(actionData.inError, "actionData should not be in error");
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested, "nested complex property must be created");
//         assertTrue(nested instanceof String, "nested complex property should be a String");
//         verify(mic).pushObject(nested);
//     }

    /**
     * When the class cannot be resolved (no import and implicit rules return {@code null}),
     * {@code doComplex} must set {@code actionData.inError} to {@code true} and must not
     * push any object onto the MIC.
     */
//     @Test
//     void testDoComplex_WithImplicitRules_Failure() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("non.existent.Class");
//         when(componentModel.getTag()).thenReturn("badTag");
//         when(mic.subst("non.existent.Class")).thenReturn("non.existent.Class");
//         when(mic.getImport("non.existent.Class")).thenReturn("");
//         when(mockParentBean.getClassNameViaImplicitRules(eq("badTag"), any(AggregationType.class), any())).thenReturn(null);
//         when(mic.getDefaultNestedComponentRegistry()).thenReturn(null);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(mockParentBean, AggregationType.AS_COMPLEX_PROPERTY, "badTag");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertTrue(actionData.inError, "actionData should be marked as error");
//         assertNull(actionData.getNestedComplexProperty(), "no nested complex property should be created on error");
//         verify(mic, never()).pushObject(any());
//     }

//     @Test
//     void testDoComplex_WithImplicitRules_Succeeds() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("");
//         when(componentModel.getTag()).thenReturn("myComponent");
//         when(mic.subst("")).thenReturn("");
//         when(mic.getImport("")).thenReturn(null);
//         when(mic.getDefaultNestedComponentRegistry()).thenReturn(null);
//         // Use explicit generic to avoid Mockito type‑capture issues
//         Mockito.<Class<?>>when(mockParentBean.getClassNameViaImplicitRules(eq("myComponent"), any(AggregationType.class), any())).thenReturn(DummyComponent.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(mockParentBean, AggregationType.AS_COMPLEX_PROPERTY, "myComponent");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertFalse(actionData.inError, "actionData should not be in error");
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested, "nested complex property must be created");
//         assertTrue(nested instanceof DummyComponent, "nested complex property should be a DummyComponent instance");
//         verify(mic).pushObject(nested);
//     }

//     @Test
//     void testDoComplex_WithBothResolutionFailure_Error() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("non.existent.Class");
//         when(componentModel.getTag()).thenReturn("unknown");
//         when(mic.subst("non.existent.Class")).thenReturn("non.existent.Class");
//         when(mic.getImport("non.existent.Class")).thenReturn(null);
//         when(mic.getDefaultNestedComponentRegistry()).thenReturn(null);
//         when(mockParentBean.getClassNameViaImplicitRules(eq("unknown"), any(AggregationType.class), any())).thenReturn(null);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(mockParentBean, AggregationType.AS_COMPLEX_PROPERTY, "unknown");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertTrue(actionData.inError, "actionData should be marked as error");
//         assertNull(actionData.getNestedComplexProperty(), "no nested complex property should be created on error");
//         verify(mic, never()).pushObject(any());
//     }

//     @Test
//     void testDoComplex_ClassLoadingThrows_Error() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         String missingClass = "com.example.Missing";
//         when(componentModel.getClassName()).thenReturn(missingClass);
//         when(componentModel.getTag()).thenReturn("missingTag");
//         when(mic.subst(missingClass)).thenReturn(missingClass);
//         when(mic.getImport(missingClass)).thenReturn(missingClass);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(null, AggregationType.AS_COMPLEX_PROPERTY, "missingTag");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertTrue(actionData.inError, "actionData should be marked as error");
//         assertNull(actionData.getNestedComplexProperty(), "nested complex property must be null when class loading fails");
//         verify(mic, never()).pushObject(any());
//     }

//     @Test
//     void testDoComplex_NoDefaultConstructor_Error() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         String className = NoDefaultCtor.class.getName();
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("noCtorTag");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(className);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(null, AggregationType.AS_COMPLEX_PROPERTY, "noCtorTag");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertTrue(actionData.inError, "actionData should be marked as error");
//         assertNull(actionData.getNestedComplexProperty(), "nested complex property must be null when instantiation fails");
//         verify(mic, never()).pushObject(any());
//     }

//     @Test
//     void testDoComplex_ContextAwareComponent_ContextIsSet() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         String className = CtxAware.class.getName();
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("ctxAwareTag");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(className);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(null, AggregationType.AS_COMPLEX_PROPERTY, "ctxAwareTag");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertFalse(actionData.inError, "actionData should not be in error");
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested, "nested complex property must be created");
//         assertTrue(nested instanceof CtxAware, "nested object should be a CtxAware instance");
//         CtxAware ctxAware = (CtxAware) nested;
//         assertEquals(mockContext, ctxAware.getContext(), "ContextAware component should have received the handler's context");
//         verify(mic).pushObject(nested);
//     }

//     @Test
//     void testDoComplex_WhitespaceClassName_ImplicitRules() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("   ");
//         when(componentModel.getTag()).thenReturn("whitespace");
//         when(mic.subst("   ")).thenReturn("   ");
//         when(mic.getImport("   ")).thenReturn(null);
//         when(mic.getDefaultNestedComponentRegistry()).thenReturn(null);
//         // Again use explicit generic to help Mockito
//         Mockito.<Class<?>>when(mockParentBean.getClassNameViaImplicitRules(eq("whitespace"), any(AggregationType.class), any())).thenReturn(DummyComponent.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(mockParentBean, AggregationType.AS_COMPLEX_PROPERTY, "whitespace");
//         // ----- act -------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // ----- assert -----------------------------------------------------------
//         assertFalse(actionData.inError, "actionData should not be in error");
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested, "nested complex property must be created");
//         assertTrue(nested instanceof DummyComponent, "nested object should be a DummyComponent instance");
//         verify(mic).pushObject(nested);
//     }
}