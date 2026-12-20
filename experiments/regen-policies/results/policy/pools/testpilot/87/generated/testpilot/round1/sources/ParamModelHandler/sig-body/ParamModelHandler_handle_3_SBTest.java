package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}.
 * The test verifies that the handler correctly substitutes the name and value,
 * obtains the target object from the interpretation context and finally sets the
 * property on that object.
 */
public class ParamModelHandler_handle_3_SBTest {

    /** Simple bean used to verify that a property is set via {@link PropertySetter}. */
    public static class TestBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- arrange -------------------------------------------------------
        // a bean on which the property will be set
        TestBean bean = new TestBean();

        // a ParamModel with placeholders that will be substituted
        ParamModel paramModel = new ParamModel();
        paramModel.setName("${name}");
        paramModel.setValue("${value}");

        // mock the ModelInterpretationContext
        ModelInterpretationContext intercon = Mockito.mock(ModelInterpretationContext.class);
        // substitution logic: replace placeholders with concrete strings
        Mockito.when(intercon.subst("${name}")).thenReturn("foo");
        Mockito.when(intercon.subst("${value}")).thenReturn("bar");
        // the object that the handler should operate on
        Mockito.when(intercon.peekObject()).thenReturn(bean);

        // the handler under test
        ParamModelHandler handler = new ParamModelHandler();
        // a dummy Context – the handler forwards it to PropertySetter but the
        // setter does not use it for this test
        Context dummyContext = Mockito.mock(Context.class);
        handler.setContext(dummyContext);
        // ensure the handler has a BeanDescriptionCache (it creates one by default,
        // but we set it explicitly for clarity)
        handler.setBeanDescriptionCache(new BeanDescriptionCache());

        // ----- act -----------------------------------------------------------
        handler.handle(intercon, paramModel);

        // ----- assert --------------------------------------------------------
        // after handling, the bean's "foo" property must have been set to "bar"
        assertEquals("Property 'foo' should have been set to the substituted value",
                     "bar", bean.getFoo());
    }
}
