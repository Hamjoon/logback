package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ParamModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- arrange -------------------------------------------------------
        // Mock Logback context (not used directly by the test logic)
        Context context = Mockito.mock(Context.class);

        // BeanDescriptionCache now requires a Context in its constructor
        BeanDescriptionCache beanDescriptionCache = new BeanDescriptionCache(context);

        // Instance of the handler under test
        ParamModelHandler handler = new ParamModelHandler(context, beanDescriptionCache);

        // Simple bean that will receive the property set by the handler
        TestBean bean = new TestBean();

        // Mock interpretation context
        ModelInterpretationContext intercon = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(intercon.subst("rawName")).thenReturn("myProp");   // name substitution
        Mockito.when(intercon.subst("rawValue")).thenReturn("value");   // value substitution
        Mockito.when(intercon.peekObject()).thenReturn(bean);          // object on the stack

        // Mock ParamModel
        ParamModel paramModel = Mockito.mock(ParamModel.class);
        Mockito.when(paramModel.getName()).thenReturn("rawName");
        Mockito.when(paramModel.getValue()).thenReturn("rawValue");

        // ----- act -----------------------------------------------------------
        handler.handle(intercon, paramModel);

        // ----- assert --------------------------------------------------------
        assertEquals("value", bean.getMyProp());
    }

    /**
     * Minimal bean with a single writable property used by the test.
     */
    public static class TestBean {
        private String myProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }
    }
}
