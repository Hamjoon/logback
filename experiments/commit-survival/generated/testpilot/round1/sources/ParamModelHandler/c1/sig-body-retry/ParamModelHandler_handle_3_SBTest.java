package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ParamModelHandler;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}.
 * The test verifies that:
 * <ul>
 *   <li>Variable substitution is performed on both the name and the value.</li>
 *   <li>The substituted name is used as the property name on the target bean.</li>
 *   <li>The substituted value is stored in the bean via its setter.</li>
 * </ul>
 */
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
        // Mock the ParamModel to return placeholder strings for name/value.
        ParamModel paramModel = Mockito.mock(ParamModel.class);
        Mockito.when(paramModel.getName()).thenReturn("${name}");
        Mockito.when(paramModel.getValue()).thenReturn("${value}");

        // Create a bean that will receive the property.
        TestBean bean = new TestBean();

        // Mock the ModelInterpretationContext.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // Variable substitution: "${name}" -> "myProp", "${value}" -> "substitutedValue"
        Mockito.when(mic.subst("${name}")).thenReturn("myProp");
        Mockito.when(mic.subst("${value}")).thenReturn("substitutedValue");
        // peekObject should return the bean instance.
        Mockito.when(mic.peekObject()).thenReturn(bean);

        // Mock Context (only needed to be passed to BeanDescriptionCache and the handler).
        Context context = Mockito.mock(Context.class);

        // BeanDescriptionCache needs a Context in its constructor.
        BeanDescriptionCache cache = new BeanDescriptionCache(context);

        // Instantiate the handler with the required constructor arguments.
        ParamModelHandler handler = new ParamModelHandler(context, cache);

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, paramModel);

        // ----- Assert ---------------------------------------------------------
        // The bean's setter should have been invoked with the substituted value.
        assertEquals("substitutedValue", bean.getMyProp());
    }
}
