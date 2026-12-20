package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ParamModelHandler_handle_Test {

    @Mock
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

        private String dynamicNameValue;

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

    @BeforeEach
    void setupBeforeEach() {
        // initialise the cache with the (mocked) context
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        // create the handler under test (the real constructor is assumed to exist)
        handler = new ParamModelHandler(mockContext, beanDescriptionCache);
    }

    /**
     * Verifies that {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly substitutes the name and value, obtains the target object from the
     * interpretation context and sets the property via {@link PropertySetter}.
     */
    @Test
    void handle_setsPropertyOnTargetObject() throws ModelHandlerException {
        // ----- GIVEN ---------------------------------------------------------
        // a simple bean that will receive the property
        DummyBean targetBean = new DummyBean();
        // mock the interpretation context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        // variable substitution – for the test we just echo the input
        when(mic.subst("myValue")).thenReturn("myValue");
        when(mic.subst("myProp")).thenReturn("myProp");
        // mock the ParamModel
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("myProp");
        when(paramModel.getValue()).thenReturn("myValue");
        // ----- WHEN ----------------------------------------------------------
        handler.handle(mic, paramModel);
        // ----- THEN ----------------------------------------------------------
        assertEquals("myValue", targetBean.getMyProp(), "The property should have been set on the target bean with the substituted value");
    }

    @Test
    void handle_variableSubstitutionInNameAndValue() throws ModelHandlerException {
        DummyBean targetBean = new DummyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        when(mic.subst("${varName}")).thenReturn("dynamicName");
        when(mic.subst("${varValue}")).thenReturn("dynamicValue");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("${varName}");
        when(paramModel.getValue()).thenReturn("${varValue}");
        handler.handle(mic, paramModel);
        // Property name is "dynamicName", value is "dynamicValue"
        assertEquals("dynamicValue", targetBean.getDynamicName(), "Property set after substitution should match the dynamic values");
    }

    @Test
    void handle_emptyNameThrowsException() {
        DummyBean targetBean = new DummyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        // empty after substitution
        when(mic.subst("")).thenReturn("");
        when(mic.subst("someValue")).thenReturn("someValue");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("");
        when(paramModel.getValue()).thenReturn("someValue");
        assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "An empty property name should lead to a ModelHandlerException");
    }

    @Test
    void handle_emptyValueIsSet() throws ModelHandlerException {
        DummyBean targetBean = new DummyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        when(mic.subst("someProp")).thenReturn("someProp");
        // empty value after substitution
        when(mic.subst("")).thenReturn("");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("someProp");
        when(paramModel.getValue()).thenReturn("");
        handler.handle(mic, paramModel);
        assertEquals("", targetBean.getSomeProp(), "The bean property should be set to an empty string");
    }

    @Test
    void handle_nullPeekObjectThrowsException() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(null);
        when(mic.subst("prop")).thenReturn("prop");
        when(mic.subst("val")).thenReturn("val");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("prop");
        when(paramModel.getValue()).thenReturn("val");
        assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "A null target object should cause a NullPointerException");
    }

    @Test
    void handle_propertyNotWritableThrowsException() {
        ReadOnlyBean targetBean = new ReadOnlyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        when(mic.subst("readonly")).thenReturn("readonly");
        when(mic.subst("value")).thenReturn("value");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("readonly");
        when(paramModel.getValue()).thenReturn("value");
        assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Attempting to set a read‑only property should raise ModelHandlerException");
    }

    @Test
    void handle_beanDescriptionCacheNullThrowsException() throws Exception {
        // Force the internal cache to null via reflection
        Field cacheField = ParamModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        cacheField.set(handler, null);
        DummyBean targetBean = new DummyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        when(mic.subst("prop")).thenReturn("prop");
        when(mic.subst("val")).thenReturn("val");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("prop");
        when(paramModel.getValue()).thenReturn("val");
        assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "A null BeanDescriptionCache should cause a NullPointerException when PropertySetter is created");
    }

    @Test
    void handle_modelNotParamModelThrowsClassCastException() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // plain Model, not ParamModel
        Model nonParamModel = mock(Model.class);
        assertThrows(ClassCastException.class, () -> handler.handle(mic, nonParamModel), "Passing a non‑ParamModel should result in a ClassCastException");
    }

    @Test
    void handle_substitutionReturnsNullNameThrowsException() {
        DummyBean targetBean = new DummyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        // name becomes null
        when(mic.subst("anyName")).thenReturn(null);
        when(mic.subst("anyValue")).thenReturn("someValue");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("anyName");
        when(paramModel.getValue()).thenReturn("anyValue");
        assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Null property name after substitution should raise ModelHandlerException");
    }

    @Test
    void handle_substitutionReturnsNullValueThrowsException() {
        DummyBean targetBean = new DummyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        when(mic.subst("validProp")).thenReturn("validProp");
        // value becomes null
        when(mic.subst("anyValue")).thenReturn(null);
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("validProp");
        when(paramModel.getValue()).thenReturn("anyValue");
        assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Null property value after substitution should raise ModelHandlerException");
    }

    @Test
    void handle_nullContextThrowsException() throws Exception {
        // set the handler's context field to null via reflection
        Field ctxField = ParamModelHandler.class.getSuperclass().getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, null);
        DummyBean targetBean = new DummyBean();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(targetBean);
        when(mic.subst("prop")).thenReturn("prop");
        when(mic.subst("val")).thenReturn("val");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("prop");
        when(paramModel.getValue()).thenReturn("val");
        assertThrows(NullPointerException.class, () -> handler.handle(mic, paramModel), "A null Context should cause a NullPointerException when injected into PropertySetter");
    }

    @Test
    void handle_peekObjectNonBeanThrowsException() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(Integer.valueOf(5));
        when(mic.subst("someProp")).thenReturn("someProp");
        when(mic.subst("someVal")).thenReturn("someVal");
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("someProp");
        when(paramModel.getValue()).thenReturn("someVal");
        assertThrows(ModelHandlerException.class, () -> handler.handle(mic, paramModel), "Providing a non‑bean target should cause PropertySetter to throw ModelHandlerException");
    }

    @Test
    void handle_substitutionThrowsExceptionPropagates() {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(new DummyBean());
        when(mic.subst(anyString())).thenThrow(new IllegalStateException("Substitution failed"));
        ParamModel paramModel = mock(ParamModel.class);
        when(paramModel.getName()).thenReturn("any");
        when(paramModel.getValue()).thenReturn("any");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, paramModel), "RuntimeException from substitution should propagate unchanged");
        assertEquals("Substitution failed", ex.getMessage());
    }
}
