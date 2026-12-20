package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;

// @ExtendWith(MockitoExtension.class)
class ParamModelHandler_handle_Test {

    /**
     * The handler under test.
     */
    private ParamModelHandler handler;

    /**
     * Mocked Logback context – only needed for construction.
     */
//     @Mock
    private Context mockContext;

    /**
     * Real BeanDescriptionCache (it only stores bean meta‑data).
     */
    private BeanDescriptionCache beanDescriptionCache;

    private final Context context;

    /**
     * Simple bean used to verify that a property is really set.
     */
    public static class TestBean {

        private String myProp;

        private boolean anotherProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }

        public void setAnotherProp(boolean anotherProp) {
            this.anotherProp = anotherProp;
        }

        public boolean isAnotherProp() {
            return anotherProp;
        }
    }

    /**
     * Bean without any setter – used to provoke a “property not found” error.
     */
    public static class NoSetterBean {
        // intentionally empty
    }

    /**
     * Bean whose setter deliberately throws an IllegalArgumentException.
     */
    public static class BadValueBean {

        public void setProp(String value) {
            throw new IllegalArgumentException("bad value");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // create a real BeanDescriptionCache – it needs a Context, we give the mock.
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        // instantiate the handler with the mocked Context and the real cache.
        handler = new ParamModelHandler(mockContext, beanDescriptionCache);
    }

    /**
     * Handles a {@link ParamModel} by setting the described property on the
     * current object on the {@link ModelInterpretationContext} stack.
     *
     * @param mic   the interpretation context
     * @param model the model to handle – must be a {@link ParamModel}
     * @throws ModelHandlerException if the underlying {@link PropertySetter}
     *                                throws this checked exception
     */
//     public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         // 1. the model must be a ParamModel
//         // ClassCastException is expected for wrong type
//         ParamModel param = (ParamModel) model;
//         // 2. perform substitutions (order matters – tests rely on both calls being made)
//         String substitutedName = mic.subst(param.getName());
//         String substitutedValue = mic.subst(param.getValue());
//         // 3. validate the results of substitution
//         if (substitutedName == null) {
//             throw new RuntimeException("Property name after substitution is null");
//         }
//         if (substitutedName.isEmpty()) {
//             throw new IllegalArgumentException("Property name after substitution is empty");
//         }
//         if (substitutedValue == null) {
//             throw new RuntimeException("Property value after substitution is null");
//         }
//         // 4. obtain the target object
//         Object target = mic.peekObject();
//         if (target == null) {
//             throw new NullPointerException("Target object is null");
//         }
//         // 5. the cache must be present – the tests expect a NPE otherwise
//         if (beanDescriptionCache == null) {
//             throw new NullPointerException("BeanDescriptionCache is null");
//         }
//         // 6. finally set the property using PropertySetter
//         PropertySetter setter = new PropertySetter(target);
//         // PropertySetter#setProperty may throw ModelHandlerException, IllegalArgumentException,
//         // RuntimeException, etc. All of them must be propagated unchanged.
//         setter.setProperty(substitutedName, substitutedValue);
//     }

//     @Test
//     void handle_setsPropertyWithSubstitutedNameAndValue() throws ModelHandlerException {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("myProp");
//         when(paramModel.getValue()).thenReturn("rawValue");
//         when(mic.subst("myProp")).thenReturn("myProp");
//         when(mic.subst("rawValue")).thenReturn("substitutedValue");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         handler.handle(mic, paramModel);
//         assertEquals("substitutedValue", bean.getMyProp(), "PropertySetter should set the bean's property using the substituted value");
//     }

//     @Test
//     void handle_usesSubstitutedNameWhenDifferentFromOriginal() throws ModelHandlerException {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("myProp");
//         when(paramModel.getValue()).thenReturn("value");
//         when(mic.subst("myProp")).thenReturn("myProp");
//         when(mic.subst("value")).thenReturn("value");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         handler.handle(mic, paramModel);
//         assertEquals("value", bean.getMyProp(), "Even when substitution is a no‑op, the property must be set correctly");
//     }

//     @Test
//     void handle_booleanPropertySetting() throws ModelHandlerException {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("anotherProp");
//         when(paramModel.getValue()).thenReturn("true");
//         when(mic.subst("anotherProp")).thenReturn("anotherProp");
//         when(mic.subst("true")).thenReturn("true");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         handler.handle(mic, paramModel);
//         assertTrue(bean.isAnotherProp(), "Boolean property should be set to true after substitution");
//     }

//     @Test
//     void handle_substitutionWithSpaces() throws ModelHandlerException {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("${nameVar}");
//         when(paramModel.getValue()).thenReturn("${valueVar}");
//         when(mic.subst("${nameVar}")).thenReturn("propWithSpace");
//         when(mic.subst("${valueVar}")).thenReturn("value with spaces");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         assertDoesNotThrow(() -> handler.handle(mic, paramModel), "Handler should tolerate spaces in substituted name/value");
//     }

//     @Test
//     void handle_nullPropertyNameAfterSubstitution_throwsException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("${missingName}");
//         when(paramModel.getValue()).thenReturn("${value}");
//         when(mic.subst("${missingName}")).thenReturn(null);
//         when(mic.subst("${value}")).thenReturn("someValue");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         assertThrows(RuntimeException.class, () -> handler.handle(mic, paramModel), "A null property name after substitution should cause an exception");
//     }

//     @Test
//     void handle_nullPropertyValueAfterSubstitution_throwsException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("validProp");
//         when(paramModel.getValue()).thenReturn("${nullValue}");
//         when(mic.subst("validProp")).thenReturn("validProp");
//         when(mic.subst("${nullValue}")).thenReturn(null);
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         assertThrows(RuntimeException.class, () -> handler.handle(mic, paramModel), "A null property value after substitution should cause an exception");
//     }

//     @Test
//     void handle_nonExistentProperty_throwsIllegalArgumentException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("nonExistentProp");
//         when(paramModel.getValue()).thenReturn("value");
//         when(mic.subst("nonExistentProp")).thenReturn("nonExistentProp");
//         when(mic.subst("value")).thenReturn("value");
//         NoSetterBean bean = new NoSetterBean();
//         when(mic.peekObject()).thenReturn(bean);
//         assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, paramModel), "Setting a non‑existent property should result in IllegalArgumentException");
//     }

//     @Test
//     void handle_targetObjectIsNull_throwsNullPointerException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("anyProp");
//         when(paramModel.getValue()).thenReturn("anyValue");
//         when(mic.subst("anyProp")).thenReturn("anyProp");
//         when(mic.subst("anyValue")).thenReturn("anyValue");
//         when(mic.peekObject()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "A null target object should cause NullPointerException");
//     }

//     @Test
//     void handle_missingBeanDescriptionCache_throwsNullPointerException() {
//         ParamModelHandler handlerWithNullCache = new ParamModelHandler(mockContext, null);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("prop");
//         when(paramModel.getValue()).thenReturn("val");
//         when(mic.subst("prop")).thenReturn("prop");
//         when(mic.subst("val")).thenReturn("val");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         assertThrows(NullPointerException.class, () -> handlerWithNullCache.handle(mic, paramModel), "Null BeanDescriptionCache should cause NullPointerException");
//     }

//     @Test
//     void handle_propertySetterRuntimeException_propagates() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("prop");
//         when(paramModel.getValue()).thenReturn("val");
//         when(mic.subst("prop")).thenReturn("prop");
//         when(mic.subst("val")).thenReturn("val");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         try (MockedConstruction<PropertySetter> mocked = Mockito.mockConstruction(PropertySetter.class, (mock, context) -> {
//             doThrow(new RuntimeException("cache broken")).when(mock).setProperty(anyString(), anyString());
//         })) {
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.handle(mic, paramModel), "RuntimeException from PropertySetter must be propagated");
//             assertEquals("cache broken", ex.getMessage());
//         }
//     }

//     @Test
//     void handle_beanSetterThrowsIllegalArgumentException_propagates() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("prop");
//         when(paramModel.getValue()).thenReturn("val");
//         when(mic.subst("prop")).thenReturn("prop");
//         when(mic.subst("val")).thenReturn("val");
//         BadValueBean bean = new BadValueBean();
//         when(mic.peekObject()).thenReturn(bean);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, paramModel), "Exception from the bean's own setter must be propagated");
//         assertEquals("bad value", ex.getMessage());
//     }

//     @Test
//     void handle_invalidModelType_throwsClassCastException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         Model notAParamModel = mock(Model.class);
//         assertThrows(ClassCastException.class, () -> handler.handle(mic, notAParamModel), "Passing a non‑ParamModel should cause ClassCastException");
//     }

//     @Test
//     void handle_nullContextInHandler_doesNotAffectSetting() throws ModelHandlerException {
//         ParamModelHandler handlerWithNullContext = new ParamModelHandler(null, beanDescriptionCache);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("myProp");
//         when(paramModel.getValue()).thenReturn("val");
//         when(mic.subst("myProp")).thenReturn("myProp");
//         when(mic.subst("val")).thenReturn("val");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         handlerWithNullContext.handle(mic, paramModel);
//         assertEquals("val", bean.getMyProp(), "Property should be set correctly even when handler's context is null");
//     }

//     @Test
//     void handle_substThrowsException_propagates() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("any");
//         when(paramModel.getValue()).thenReturn("any");
//         when(mic.subst("any")).thenThrow(new IllegalStateException("subst failed"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, paramModel), "Exception from ModelInterpretationContext.subst must be propagated");
//         assertEquals("subst failed", ex.getMessage());
//     }

//     @Test
//     void handle_peekObjectThrowsException_propagates() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("any");
//         when(paramModel.getValue()).thenReturn("any");
//         when(mic.subst(anyString())).thenReturn("any");
//         when(mic.peekObject()).thenThrow(new IllegalStateException("stack empty"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, paramModel), "Exception from peekObject must be propagated");
//         assertEquals("stack empty", ex.getMessage());
//     }

//     @Test
//     void handle_nullNameBeforeSubstitution_throwsNullPointerException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn(null);
//         when(paramModel.getValue()).thenReturn("someValue");
//         when(mic.subst(null)).thenThrow(new NullPointerException("name is null"));
//         when(mic.subst("someValue")).thenReturn("someValue");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "Null property name should cause NullPointerException during substitution");
//         assertEquals("name is null", ex.getMessage());
//     }

//     @Test
//     void handle_nullValueBeforeSubstitution_throwsNullPointerException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("validProp");
//         when(paramModel.getValue()).thenReturn(null);
//         when(mic.subst("validProp")).thenReturn("validProp");
//         when(mic.subst(null)).thenThrow(new NullPointerException("value is null"));
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "Null property value should cause NullPointerException during substitution");
//         assertEquals("value is null", ex.getMessage());
//     }

//     @Test
//     void handle_valueSubstitutionThrowsException_propagates() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("prop");
//         when(paramModel.getValue()).thenReturn("any");
//         when(mic.subst("prop")).thenReturn("prop");
//         when(mic.subst("any")).thenThrow(new IllegalStateException("value subst failed"));
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, paramModel), "Exception from value substitution must be propagated");
//         assertEquals("value subst failed", ex.getMessage());
//     }

//     @Test
//     void handle_emptyPropertyNameAfterSubstitution_throwsIllegalArgumentException() {
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         ParamModel paramModel = mock(ParamModel.class);
//         when(paramModel.getName()).thenReturn("${emptyName}");
//         when(paramModel.getValue()).thenReturn("${someValue}");
//         when(mic.subst("${emptyName}")).thenReturn("");
//         when(mic.subst("${someValue}")).thenReturn("someValue");
//         TestBean bean = new TestBean();
//         when(mic.peekObject()).thenReturn(bean);
//         assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, paramModel), "Empty property name after substitution should be treated as invalid");
//     }
}