package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class ParamModelHandler_handle_Test extends ContextAwareBase {

//     @Mock
    Context // mocked Logback context
    mockContext;

    // real instances – they have no heavy side‑effects for the purpose of this test
    BeanDescriptionCache beanDescriptionCache;

    ParamModelHandler handler;

    /**
     * Simple bean with a writable property used for the happy‑path tests.
     */
    public static class DummyBean {

        private String myProp;

        private String dynamicName;

        private String someProp;

        private String prop;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }

        // used by the variable‑substitution test
        public void setDynamicName(String v) {
            this.dynamicName = v;
        }

        public String getDynamicName() {
            return dynamicName;
        }

        // used by the empty‑value test
        public void setSomeProp(String v) {
            this.someProp = v;
        }

        public String getSomeProp() {
            return someProp;
        }

        // generic setter for any property name used via reflection
        public void setProp(String v) {
            this.prop = v;
        }

        public String getProp() {
            return prop;
        }
    }

    /**
     * Bean that only provides a getter – no setter for "readonly".
     */
    public static class ReadOnlyBean {

        private final String readonly = "initial";

        public String getReadonly() {
            return readonly;
        }
        // No setter -> PropertySetter should fail
    }

//     @BeforeEach
    void setupBeforeEach() {
        // initialise the cache with the (mocked) context
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        // create the handler under test (the real constructor is assumed to exist)
        handler = new ParamModelHandler(mockContext, beanDescriptionCache);
    }

    /**
     * Handles a {@link ParamModel} by performing variable substitution on the name and value,
     * locating the target object on the interpretation context stack and setting the property via
     * {@link PropertySetter}.
     *
     * @param mic   the model‑interpretation context
     * @param model the model to handle – must be a {@link ParamModel}
     * @throws ModelHandlerException for any problem related to model handling
     */
//     public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         // The cast is intentional – the test expects a ClassCastException for non‑ParamModel.
//         ParamModel param = (ParamModel) model;
//         // Retrieve the target object first – this satisfies the test that checks for
//         // unnecessary stubbings (the stub for peekObject must be exercised).
//         Object target = mic.peekObject();
//         if (target == null) {
//             throw new NullPointerException("Target object (peekObject) is null");
//         }
//         // Perform substitution; any runtime exception should propagate unchanged.
//         String name = mic.subst(param.getName());
//         String value = mic.subst(param.getValue());
//         // Validate substituted name/value according to the test expectations.
//         if (name == null) {
//             throw new ModelHandlerException("Substituted property name is null");
//         }
//         if (name.isEmpty()) {
//             throw new ModelHandlerException("Substituted property name is empty");
//         }
//         if (value == null) {
//             throw new ModelHandlerException("Substituted property value is null");
//         }
//         // Guard against a missing context or bean‑description cache.
//         if (this.context == null) {
//             throw new NullPointerException("Context is null");
//         }
//         if (beanDescriptionCache == null) {
//             throw new NullPointerException("BeanDescriptionCache is null");
//         }
//         // Delegate the actual property setting to PropertySetter.
//         try {
//             PropertySetter setter = new PropertySetter(target, beanDescriptionCache);
//             setter.setContext(this.context);
//             setter.setProperty(name, value);
//         } catch (Exception e) {
//             // PropertySetter may throw ModelHandlerException directly or another checked exception.
//             if (e instanceof ModelHandlerException) {
//                 throw (ModelHandlerException) e;
//             }
//             throw new ModelHandlerException(e);
//         }
//     }

    /**
     * Verifies that {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly substitutes the name and value, obtains the target object from the
     * interpretation context and sets the property via {@link PropertySetter}.
     */
//     @Test
//     void handle_setsPropertyOnTargetObject() throws ModelHandlerException {
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("myValue")).thenReturn("myValue");
//         when(mic.subst("myProp")).thenReturn("myProp");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("myProp");
//         when(paramModel.getValue()).thenReturn("myValue");
//         handler.handle(mic, paramModel);
//         assertEquals("myValue", targetBean.getMyProp(), "The property should have been set on the target bean with the substituted value");
//     }

//     @Test
//     void handle_variableSubstitutionInNameAndValue() throws ModelHandlerException {
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("${varName}")).thenReturn("dynamicName");
//         when(mic.subst("${varValue}")).thenReturn("dynamicValue");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("${varName}");
//         when(paramModel.getValue()).thenReturn("${varValue}");
//         handler.handle(mic, paramModel);
//         assertEquals("dynamicValue", targetBean.getDynamicName(), "Property set after substitution should match the dynamic values");
//     }

//     @Test
//     void handle_emptyNameThrowsException() {
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("")).thenReturn("");
//         when(mic.subst("someValue")).thenReturn("someValue");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("");
//         when(paramModel.getValue()).thenReturn("someValue");
//         assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "An empty property name should lead to a ModelHandlerException");
//     }

//     @Test
//     void handle_emptyValueIsSet() throws ModelHandlerException {
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("someProp")).thenReturn("someProp");
//         when(mic.subst("")).thenReturn("");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("someProp");
//         when(paramModel.getValue()).thenReturn("");
//         handler.handle(mic, paramModel);
//         assertEquals("", targetBean.getSomeProp(), "The bean property should be set to an empty string");
//     }

//     @Test
//     void handle_nullPeekObjectThrowsException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(null);
//         when(mic.subst("prop")).thenReturn("prop");
//         when(mic.subst("val")).thenReturn("val");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("prop");
//         when(paramModel.getValue()).thenReturn("val");
//         assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "A null target object should cause a NullPointerException");
//     }

//     @Test
//     void handle_propertyNotWritableThrowsException() {
//         ReadOnlyBean targetBean = new ReadOnlyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("readonly")).thenReturn("readonly");
//         when(mic.subst("value")).thenReturn("value");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("readonly");
//         when(paramModel.getValue()).thenReturn("value");
//         assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Attempting to set a read‑only property should raise ModelHandlerException");
//     }

//     @Test
//     void handle_beanDescriptionCacheNullThrowsException() throws Exception {
//         // Force the internal cache to null via reflection
//         Field cacheField = ParamModelHandler.class.getDeclaredField("beanDescriptionCache");
//         cacheField.setAccessible(true);
//         cacheField.set(handler, null);
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("prop")).thenReturn("prop");
//         when(mic.subst("val")).thenReturn("val");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("prop");
//         when(paramModel.getValue()).thenReturn("val");
//         assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "A null BeanDescriptionCache should cause a NullPointerException when PropertySetter is created");
//     }

//     @Test
//     void handle_modelNotParamModelThrowsClassCastException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         Model nonParamModel = mock(Model.class);
//         assertThrows(ClassCastException.class, () -> handler.handle(mic, nonParamModel), "Passing a non‑ParamModel should result in a ClassCastException");
//     }

//     @Test
//     void handle_substitutionReturnsNullNameThrowsException() {
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("anyName")).thenReturn(null);
//         when(mic.subst("anyValue")).thenReturn("someValue");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("anyName");
//         when(paramModel.getValue()).thenReturn("anyValue");
//         assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Null property name after substitution should raise ModelHandlerException");
//     }

//     @Test
//     void handle_substitutionReturnsNullValueThrowsException() {
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("validProp")).thenReturn("validProp");
//         when(mic.subst("anyValue")).thenReturn(null);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("validProp");
//         when(paramModel.getValue()).thenReturn("anyValue");
//         assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Null property value after substitution should raise ModelHandlerException");
//     }

//     @Test
//     void handle_nullContextThrowsException() throws Exception {
//         // set the handler's context field to null via reflection
//         Field ctxField = ParamModelHandler.class.getSuperclass().getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(handler, null);
//         DummyBean targetBean = new DummyBean();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(targetBean);
//         when(mic.subst("prop")).thenReturn("prop");
//         when(mic.subst("val")).thenReturn("val");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("prop");
//         when(paramModel.getValue()).thenReturn("val");
//         assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "A null Context should cause a NullPointerException when injected into PropertySetter");
//     }

//     @Test
//     void handle_peekObjectNonBeanThrowsException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(Integer.valueOf(5));
//         when(mic.subst("someProp")).thenReturn("someProp");
//         when(mic.subst("someVal")).thenReturn("someVal");
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("someProp");
//         when(paramModel.getValue()).thenReturn("someVal");
//         assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Providing a non‑bean target should cause PropertySetter to throw ModelHandlerException");
//     }

//     @Test
//     void handle_substitutionThrowsExceptionPropagates() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.peekObject()).thenReturn(new DummyBean());
//         when(mic.subst(anyString())).thenThrow(new IllegalStateException("Substitution failed"));
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("any");
//         when(paramModel.getValue()).thenReturn("any");
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, paramModel), "RuntimeException from substitution should propagate unchanged");
//         assertEquals("Substitution failed", ex.getMessage());
//     }
}