package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ParamModelHandler_handle_3_SBTest {

    /** Simple bean used to verify that the property is set correctly. */
    public static class TestBean {
        private String myProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }
    }

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- Arrange -------------------------------------------------------
        // Mock the interpretation context
        ModelInterpretationContext intercon = Mockito.mock(ModelInterpretationContext.class);
        // Mock the ParamModel that supplies name/value
        ParamModel paramModel = Mockito.mock(ParamModel.class);
        Mockito.when(paramModel.getName()).thenReturn("myProp");
        Mockito.when(paramModel.getValue()).thenReturn("rawValue");

        // Substitution behaviour
        Mockito.when(intercon.subst("myProp")).thenReturn("myProp");               // name unchanged
        Mockito.when(intercon.subst("rawValue")).thenReturn("substitutedValue"); // value after substitution

        // The object on which the property will be set
        TestBean testBean = new TestBean();
        Mockito.when(intercon.peekObject()).thenReturn(testBean);

        // Mock Context (only stored, not used directly in the test)
        Context context = Mockito.mock(Context.class);
        // BeanDescriptionCache needs a Context in its constructor
        BeanDescriptionCache beanDescriptionCache = new BeanDescriptionCache(context);

        // Handler under test
        ParamModelHandler handler = new ParamModelHandler(context, beanDescriptionCache);

        // ----- Act -----------------------------------------------------------
        handler.handle(intercon, paramModel);

        // ----- Assert --------------------------------------------------------
        // Verify that the bean's property was set to the substituted value
        assertEquals("substitutedValue", testBean.getMyProp());

        // Verify that substitution was performed for both name and value
        Mockito.verify(intercon).subst("myProp");
        Mockito.verify(intercon).subst("rawValue");
    }
}
